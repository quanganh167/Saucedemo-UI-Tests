package saucedemo.tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import saucedemo.data.ExcelUtils;
import saucedemo.data.TestCaseData;
import saucedemo.pages.InventoryPage;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;

public final class InventoryTest extends BaseTest {
    @DataProvider
    public Object[][] inventoryCases(Method method) {
        return ExcelUtils.forMethod("Inventory", method);
    }

    @Test(dataProvider = "inventoryCases")
    public void showDefaultCatalog(TestCaseData row) {
        signIn();
        check(inventory.selectedSort(), row.value("SortMode"), "Sắp xếp mặc định");
        List<InventoryPage.Item> expected = expectedCatalog().stream()
                .sorted(Comparator.comparing(InventoryPage.Item::name)).toList();
        check(inventory.items(), expected, "Sản phẩm mặc định và đơn giá");
        verifyBadge(inventory, 0);
    }

    @Test(dataProvider = "inventoryCases")
    public void sortEntireCatalog(TestCaseData row) {
        signIn();
        inventory.sort(row.value("InitialSort"));
        inventory.sort(row.value("SortMode"));
        check(inventory.selectedSort(), row.value("SortMode"), "Chế độ trên dropdown");
        List<InventoryPage.Item> actual = inventory.items();
        List<InventoryPage.Item> expected = expectedCatalog();
        Comparator<InventoryPage.Item> byName = Comparator.comparing(InventoryPage.Item::name);
        check(actual.stream().sorted(byName).toList(), expected.stream().sorted(byName).toList(),
                "Danh tính và đơn giá của tất cả sản phẩm");
        switch (row.value("SortMode")) {
            case "az" -> check(actual, expected.stream().sorted(byName).toList(), "Tên tăng dần");
            case "za" -> check(actual, expected.stream().sorted(byName.reversed()).toList(), "Tên giảm dần");
            case "lohi", "hilo" -> {
                var order = "lohi".equals(row.value("SortMode")) ?
                        Comparator.<java.math.BigDecimal>naturalOrder() : Comparator.<java.math.BigDecimal>reverseOrder();
                check(actual.stream().map(InventoryPage.Item::price).toList(),
                        expected.stream().map(InventoryPage.Item::price).sorted(order).toList(), "Thứ tự đơn giá");
            }
            default -> throw new IllegalArgumentException("Chế độ sắp xếp không hợp lệ ở " + row.id());
        }
    }

    @Test(dataProvider = "inventoryCases")
    public void toggleOneProductFromCatalog(TestCaseData row) {
        signIn();
        String name = ExcelUtils.product(row.value("ProductCode")).name();
        check(inventory.actionLabel(name), "Add to cart", "Nhãn nút ban đầu");
        inventory.setSelected(name, true);
        check(inventory.actionLabel(name), "Remove", "Nhãn nút sau khi thêm");
        verifyBadge(inventory, 1);
        inventory.setSelected(name, false);
        check(inventory.actionLabel(name), "Add to cart", "Nhãn nút sau khi gỡ");
        verifyBadge(inventory, 0);
    }

    @Test(dataProvider = "inventoryCases")
    public void keepChosenProductsAfterSorting(TestCaseData row) {
        signIn();
        addItems(row.codes("InitialCart"));
        inventory.sort(row.value("SortMode"));
        for (String code : row.codes("ExpectedCart")) {
            String name = ExcelUtils.product(code).name();
            check(inventory.actionLabel(name), "Remove", "Sản phẩm vẫn được chọn " + name);
        }
        inventory.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "inventoryCases")
    public void openMatchingProductDetail(TestCaseData row) {
        signIn();
        var expected = ExcelUtils.product(row.value("ProductCode"));
        inventory.openDetails(expected.name());
        check(productDetail.name(), expected.name(), "Tên ở trang chi tiết");
        money(productDetail.price(), expected.price(), "Đơn giá ở trang chi tiết");
        productDetail.backToProducts();
        check(inventory.title(), "Products", "Trang trở về");
    }

    @Test(dataProvider = "inventoryCases")
    public void changeCartFromProductDetail(TestCaseData row) {
        signIn();
        addItems(row.codes("InitialCart"));
        String code = row.value("ProductCode");
        String name = ExcelUtils.product(code).name();
        inventory.openDetails(name);
        if (row.codes("InitialCart").contains(code)) {
            productDetail.remove();
        } else {
            productDetail.add();
        }
        productDetail.backToProducts();
        check(inventory.actionLabel(name), row.codes("ExpectedCart").contains(code) ? "Remove" : "Add to cart",
                "Nút sản phẩm sau khi trở về danh mục");
        inventory.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    private List<InventoryPage.Item> expectedCatalog() {
        return ExcelUtils.catalog().stream()
                .map(product -> new InventoryPage.Item(product.name(), product.price().setScale(2))).toList();
    }
}
