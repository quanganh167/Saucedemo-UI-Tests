package saucedemo.tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import saucedemo.data.ExcelUtils;
import saucedemo.data.TestCaseData;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class CheckoutTest extends BaseTest {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    @DataProvider
    public Object[][] checkoutCases(Method method) {
        return ExcelUtils.forMethod("Checkout", method);
    }

    @Test(dataProvider = "checkoutCases")
    public void rejectIncompleteCustomerDetails(TestCaseData row) {
        openInformation(row);
        fillFrom(row);
        information.next();
        check(information.error(), row.value("ExpectedError"), "Thông báo bắt buộc");
        check(information.title(), "Checkout: Your Information", "Vẫn ở bước nhập liệu");
        verifyBadge(information, row.codes("ExpectedCart").size());
    }

    @Test(dataProvider = "checkoutCases")
    public void correctOneFieldAndPreserveTheOthers(TestCaseData row) {
        openInformation(row);
        fillFrom(row);
        information.next();
        check(information.error(), row.value("ExpectedError"), "Lỗi cần sửa");
        information.dismiss();
        check(information.values(), customer(row), "Dữ liệu được giữ sau khi đóng lỗi");
        String field = row.value("FieldToCorrect");
        String value = row.value("Correction");
        information.correct(field, value);
        List<String> corrected = new ArrayList<>(customer(row));
        corrected.set(List.of("FirstName", "LastName", "PostalCode").indexOf(field), value);
        check(information.values(), corrected, "Chỉ trường cần sửa thay đổi");
        information.next();
        overview.awaitPath("/checkout-step-two.html");
        verifyLines(overview, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "checkoutCases")
    public void acceptValidCustomerDetails(TestCaseData row) {
        openInformation(row);
        fillFrom(row);
        check(information.values(), customer(row), "Giá trị trong từng ô");
        information.next();
        overview.awaitPath("/checkout-step-two.html");
        check(overview.title(), "Checkout: Overview", "Trang tổng quan");
        verifyLines(overview, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "checkoutCases")
    public void cancelInformationAndKeepTheCart(TestCaseData row) {
        openInformation(row);
        fillFrom(row);
        information.cancel();
        check(cart.title(), "Your Cart", "Trang sau khi hủy bước nhập liệu");
        verifyLines(cart, row.codes("ExpectedCart"));
        cart.startCheckout();
        check(information.values(), List.of("", "", ""), "Form mới khi bắt đầu lại");
    }

    @Test(dataProvider = "checkoutCases")
    public void reconcileOverviewTotals(TestCaseData row) {
        goToOverview(row);
        verifyOverview(row);
        check(overview.payment(), row.value("ExpectedPayment"), "Thông tin thanh toán");
        check(overview.shipping(), row.value("ExpectedShipping"), "Thông tin giao hàng");
    }

    @Test(dataProvider = "checkoutCases")
    public void recalculateAfterChangingTheCart(TestCaseData row) {
        goToOverview(row);
        verifyLines(overview, row.codes("InitialCart"));
        overview.cancel();
        inventory.openCart();
        cart.remove(ExcelUtils.product(row.value("ProductCode")).name());
        cart.startCheckout();
        fillFrom(row);
        information.next();
        overview.awaitPath("/checkout-step-two.html");
        verifyOverview(row);
    }

    @Test(dataProvider = "checkoutCases")
    public void cancelOverviewAndKeepSelectedItems(TestCaseData row) {
        goToOverview(row);
        overview.cancel();
        check(inventory.title(), "Products", "Trang sau khi hủy tổng quan");
        inventory.openCart();
        verifyLines(cart, row.codes("ExpectedCart"));
    }

    @Test(dataProvider = "checkoutCases")
    public void finishOrderAndReturnWithEmptyCart(TestCaseData row) {
        goToOverview(row);
        verifyOverview(row);
        overview.finish();
        check(complete.title(), "Checkout: Complete!", "Tiêu đề xác nhận");
        check(complete.path(), "/checkout-complete.html", "URL xác nhận");
        check(complete.message(), row.value("ExpectedConfirmation"), "Nội dung xác nhận");
        check(complete.dispatch().isBlank(), false, "Có thông tin giao đơn");
        verifyBadge(complete, 0);
        complete.backHome();
        check(inventory.title(), "Products", "Trang sau khi chọn Back Home");
        inventory.openCart();
        verifyLines(cart, List.of());
    }

    private void openInformation(TestCaseData row) {
        openCartWith(row.codes("InitialCart"));
        cart.startCheckout();
    }

    private void goToOverview(TestCaseData row) {
        openInformation(row);
        fillFrom(row);
        information.next();
        overview.awaitPath("/checkout-step-two.html");
    }

    private List<String> customer(TestCaseData row) {
        return List.of(row.value("FirstName"), row.value("LastName"), row.value("PostalCode"));
    }

    private void fillFrom(TestCaseData row) {
        information.fill(row.value("FirstName"), row.value("LastName"), row.value("PostalCode"));
    }

    private void verifyOverview(TestCaseData row) {
        check(overview.title(), "Checkout: Overview", "Tiêu đề tổng quan");
        List<String> expectedCodes = row.codes("ExpectedCart");
        verifyLines(overview, expectedCodes);
        BigDecimal expectedSubtotal = expectedCodes.stream().map(ExcelUtils::product).map(product -> product.price())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expectedTax = expectedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        money(overview.subtotal(), expectedSubtotal, "Tiền hàng");
        money(overview.tax(), expectedTax, "Thuế");
        money(overview.total(), expectedSubtotal.add(expectedTax), "Tổng thanh toán");
    }
}
