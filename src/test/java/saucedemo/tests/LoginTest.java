package saucedemo.tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import saucedemo.data.ExcelUtils;
import saucedemo.data.TestCaseData;

import java.lang.reflect.Method;

public final class LoginTest extends BaseTest {
    @DataProvider
    public Object[][] loginCases(Method method) {
        return ExcelUtils.forMethod("Login", method);
    }

    @Test(dataProvider = "loginCases")
    public void showLoginForm(TestCaseData row) {
        check(login.controlsEnabled(), true, "Ô nhập và nút Login khả dụng");
        check(login.passwordType(), row.value("ExpectedValue"), "Kiểu ô mật khẩu");
        check(login.username(), "", "Tên đăng nhập ban đầu");
    }

    @Test(dataProvider = "loginCases")
    public void openProductsWithValidCredentials(TestCaseData row) {
        submit(row);
        inventory.awaitCatalog();
        check(inventory.path(), row.value("ExpectedValue"), "URL sau đăng nhập");
        check(inventory.title(), "Products", "Tiêu đề trang danh mục");
    }

    @Test(dataProvider = "loginCases")
    public void rejectInvalidCredentials(TestCaseData row) {
        submit(row);
        check(login.error(), row.value("ExpectedError"), "Thông báo lỗi");
        check(login.path(), "/", "Vị trí sau lỗi");
    }

    @Test(dataProvider = "loginCases")
    public void dismissLoginError(TestCaseData row) {
        submit(row);
        check(login.error(), row.value("ExpectedError"), "Thông báo trước khi đóng");
        login.dismissError();
        check(login.hasError(), false, "Thông báo sau khi đóng");
        check(login.controlsEnabled(), true, "Form vẫn có thể thao tác");
    }

    @Test(dataProvider = "loginCases")
    public void correctCredentialsAfterRejection(TestCaseData row) {
        submit(row);
        check(login.error(), row.value("ExpectedError"), "Lỗi trước khi sửa");
        signIn();
        check(inventory.title(), "Products", "Màn hình sau khi sửa thông tin");
    }

    @Test(dataProvider = "loginCases")
    public void signInAgainAfterLogout(TestCaseData row) {
        submit(row);
        inventory.awaitCatalog();
        inventory.logout();
        check(login.path(), "/", "URL sau khi đăng xuất");
        check(login.controlsEnabled(), true, "Form xuất hiện lại");
        submit(row);
        check(inventory.title(), "Products", "Đăng nhập lần hai");
    }

    private void submit(TestCaseData row) {
        login.submit(row.value("Username"), row.value("Password"), "ENTER".equals(row.value("SubmitMode")));
    }
}
