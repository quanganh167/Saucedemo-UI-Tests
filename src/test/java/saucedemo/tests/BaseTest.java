package saucedemo.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import saucedemo.data.ExcelUtils;
import saucedemo.pages.*;
import saucedemo.reporting.SuiteReport;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Listeners(SuiteReport.class)
public abstract class BaseTest {
    private WebDriver driver;
    protected LoginPage login;
    protected InventoryPage inventory;
    protected ProductDetailPage productDetail;
    protected CartPage cart;
    protected CheckoutInformationPage information;
    protected CheckoutOverviewPage overview;
    protected CheckoutCompletePage complete;

    @BeforeMethod
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1400,1000", "--disable-dev-shm-usage");
        options.setExperimentalOption("prefs", Map.of("credentials_enable_service", false,
                "profile.password_manager_enabled", false, "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
        login = new LoginPage(driver);
        inventory = new InventoryPage(driver);
        productDetail = new ProductDetailPage(driver);
        cart = new CartPage(driver);
        information = new CheckoutInformationPage(driver);
        overview = new CheckoutOverviewPage(driver);
        complete = new CheckoutCompletePage(driver);
        driver.get(System.getProperty("baseUrl", "https://www.saucedemo.com/"));
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    protected void signIn() {
        login.submit("standard_user", "secret_sauce", false);
        inventory.awaitCatalog();
    }

    protected void addItems(List<String> codes) {
        for (String code : codes) {
            inventory.setSelected(ExcelUtils.product(code).name(), true);
        }
    }

    protected void openCartWith(List<String> codes) {
        signIn();
        addItems(codes);
        inventory.openCart();
    }

    protected void verifyLines(OrderListPage page, List<String> codes) {
        List<OrderListPage.Line> expected = codes.stream().map(ExcelUtils::product)
                .map(product -> new OrderListPage.Line(product.name(), product.price().setScale(2), 1)).toList();
        List<OrderListPage.Line> actual = page.lines().stream()
                .map(line -> new OrderListPage.Line(line.name(), line.price().setScale(2), line.quantity())).toList();
        check(actual, expected, "Dòng hàng theo thứ tự, tên, đơn giá và số lượng");
        verifyBadge(page, expected.size());
    }

    protected void verifyBadge(BasePage page, int expectedCount) {
        check(page.hasCartBadge(), expectedCount > 0, "Hiển thị số trên biểu tượng giỏ");
        check(page.cartCount(), expectedCount, "Số trên biểu tượng giỏ");
    }

    protected void money(BigDecimal actual, BigDecimal expected, String label) {
        check(actual.setScale(2), expected.setScale(2), label);
    }

    protected <T> void check(T actual, T expected, String label) {
        Reporter.log(label + " | Mong đợi: " + expected + " | Thực tế: " + actual);
        Assert.assertEquals(actual, expected, label);
    }
}
