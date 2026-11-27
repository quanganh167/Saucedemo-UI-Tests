package saucedemo.data;

import org.apache.poi.ss.usermodel.*;
import org.testng.annotations.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public final class ExcelUtils {
    private static final String FILE = "/SaucedemoTestData.xlsx";
    private static final DataFormatter FORMAT = new DataFormatter(Locale.US);
    private static final Map<String, List<TestCaseData>> SHEETS = readWorkbook();
    private static final Map<String, ProductData> PRODUCTS = readProducts();

    private ExcelUtils() {
    }

    public static List<ProductData> catalog() {
        return List.copyOf(PRODUCTS.values());
    }

    public static ProductData product(String code) {
        ProductData product = PRODUCTS.get(code);
        if (product == null) {
            throw new IllegalArgumentException("Mã sản phẩm không có trong Excel: " + code);
        }
        return product;
    }

    public static Object[][] forMethod(String sheet, Method method) {
        List<TestCaseData> cases = rows(sheet);
        Set<String> methods = Arrays.stream(method.getDeclaringClass().getDeclaredMethods())
                .filter(candidate -> candidate.isAnnotationPresent(Test.class))
                .map(Method::getName)
                .collect(Collectors.toSet());
        Set<String> matchedMethods = new HashSet<>();
        Set<String> ids = new HashSet<>();
        if (cases.isEmpty() || cases.size() > 50) {
            throw new IllegalArgumentException(sheet + " cần từ 1 đến 50 dòng dữ liệu");
        }
        for (TestCaseData row : cases) {
            if (row.id().equals("(chưa có mã)") || row.id().isBlank() || !ids.add(row.id())) {
                throw new IllegalArgumentException(sheet + " có mã case trống hoặc trùng: " + row.id());
            }
            String scenario = row.value("Scenario");
            if (!methods.contains(scenario)) {
                throw new IllegalArgumentException(row.id() + " không có phương thức @Test: " + scenario);
            }
            matchedMethods.add(scenario);
            if (row.value("Description").isBlank() || row.value("ExpectedResult").isBlank()) {
                throw new IllegalArgumentException(row.id() + " thiếu mô tả hoặc kết quả mong đợi");
            }
            for (String column : List.of("InitialCart", "ExpectedCart")) {
                if (row.cells().containsKey(column)) {
                    row.codes(column).forEach(ExcelUtils::product);
                }
            }
            String target = row.cells().getOrDefault("ProductCode", "");
            if (!target.isBlank()) {
                product(target);
            }
        }
        if (!matchedMethods.equals(methods)) {
            methods.removeAll(matchedMethods);
            throw new IllegalArgumentException(sheet + " thiếu dữ liệu cho " + methods);
        }
        return cases.stream().filter(row -> row.value("Scenario").equals(method.getName()))
                .map(row -> new Object[]{row}).toArray(Object[][]::new);
    }

    private static List<TestCaseData> rows(String name) {
        List<TestCaseData> rows = SHEETS.get(name);
        if (rows == null) {
            throw new IllegalArgumentException("Thiếu sheet " + name + " trong " + FILE);
        }
        return rows;
    }

    private static Map<String, ProductData> readProducts() {
        Map<String, ProductData> products = new LinkedHashMap<>();
        for (TestCaseData row : rows("Products")) {
            String code = row.value("ProductCode");
            ProductData product = new ProductData(code, row.value("ProductName"), new BigDecimal(row.value("Price")));
            if (code.isBlank() || product.name().isBlank() || products.putIfAbsent(code, product) != null) {
                throw new IllegalArgumentException("Dòng sản phẩm thiếu dữ liệu hoặc trùng mã: " + code);
            }
        }
        if (products.isEmpty()) {
            throw new IllegalArgumentException("Sheet Products không có sản phẩm");
        }
        return Collections.unmodifiableMap(products);
    }

    private static Map<String, List<TestCaseData>> readWorkbook() {
        try (var input = ExcelUtils.class.getResourceAsStream(FILE)) {
            if (input == null) {
                throw new IllegalStateException("Không tìm thấy " + FILE + " trong test resources");
            }
            try (Workbook workbook = WorkbookFactory.create(input)) {
                Map<String, List<TestCaseData>> sheets = new HashMap<>();
                for (Sheet sheet : workbook) {
                    sheets.put(sheet.getSheetName(), readSheet(sheet));
                }
                return Map.copyOf(sheets);
            }
        } catch (IOException error) {
            throw new IllegalStateException("Lỗi đọc " + FILE, error);
        }
    }

    private static List<TestCaseData> readSheet(Sheet sheet) {
        Row header = sheet.getRow(0);
        if (header == null || header.getLastCellNum() <= 0) {
            throw new IllegalArgumentException(sheet.getSheetName() + " thiếu tiêu đề cột");
        }
        List<String> columns = new ArrayList<>();
        for (int index = 0; index < header.getLastCellNum(); index++) {
            String name = cell(header.getCell(index)).strip();
            if (name.isEmpty() || columns.contains(name)) {
                throw new IllegalArgumentException(sheet.getSheetName() + " có tiêu đề cột trống hoặc trùng");
            }
            columns.add(name);
        }

        List<TestCaseData> rows = new ArrayList<>();
        for (Row row : sheet) {
            if (row.getRowNum() == 0) {
                continue;
            }
            Map<String, String> cells = new LinkedHashMap<>();
            for (int index = 0; index < columns.size(); index++) {
                cells.put(columns.get(index), cell(row.getCell(index)));
            }
            if (cells.values().stream().anyMatch(value -> !value.isEmpty())) {
                rows.add(new TestCaseData(Map.copyOf(cells)));
            }
        }
        return List.copyOf(rows);
    }

    private static String cell(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        return FORMAT.formatCellValue(cell);
    }
}
