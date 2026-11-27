package saucedemo.tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import saucedemo.data.ExcelUtils;
import saucedemo.data.TestCaseData;

import java.lang.reflect.Method;

public final class CartTest extends BaseTest {
    @DataProvider
    public Object[][] cartCases(Method method) {
        return ExcelUtils.forMethod("Cart", method);
    }

    @Test(dataProvider = "cartCases")
    public void showCartLinesAndButtons(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        check(cart.title(), "Your Cart", "Tiêu đề trang giỏ");
        check(cart.navigationEnabled(), true, "Continue Shopping và Checkout khả dụng");
        verifyLines(cart, row.codes("ExpectedCart"));
        for (String code : row.codes("ExpectedCart")) {
            String name = ExcelUtils.product(code).name();
            check(cart.removeLabel(name), "Remove", "Nút gỡ của " + name);
        }
    }

    @Test(dataProvider = "cartCases")
    public void removeOnlyTargetLine(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        String name = ExcelUtils.product(row.value("ProductCode")).name();
        cart.remove(name);
        verifyLines(cart, row.codes("ExpectedCart"));
        cart.continueShopping();
        check(inventory.actionLabel(name), "Add to cart", "Nút trên danh mục của món đã gỡ");
    }

    @Test(dataProvider = "cartCases")
    public void continueShoppingAndAddProduct(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        cart.continueShopping();
        addItems(java.util.List.of(row.value("ProductCode")));
        inventory.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "cartCases")
    public void readdRemovedProduct(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        String code = row.value("ProductCode");
        cart.remove(ExcelUtils.product(code).name());
        cart.continueShopping();
        addItems(java.util.List.of(code));
        inventory.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "cartCases")
    public void keepCartStateAfterReload(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        if (!row.value("ProductCode").isEmpty()) {
            cart.remove(ExcelUtils.product(row.value("ProductCode")).name());
        }
        cart.reload();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "cartCases")
    public void followProductLinkFromCart(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        var product = ExcelUtils.product(row.value("ProductCode"));
        cart.openProduct(product.name());
        check(productDetail.name(), product.name(), "Sản phẩm được mở từ giỏ");
        money(productDetail.price(), product.price(), "Giá trên trang chi tiết");
        productDetail.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "cartCases")
    public void navigateFromCartToCheckout(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        cart.startCheckout();
        check(information.title(), "Checkout: Your Information", "Màn hình checkout đầu tiên");
        verifyBadge(information, row.codes("ExpectedCart").size());
    }
}
