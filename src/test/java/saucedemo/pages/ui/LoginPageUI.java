package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class LoginPageUI {
    private LoginPageUI() {}

    public static final By USERNAME = By.xpath("//*[@data-test='username']");
    public static final By PASSWORD = By.xpath("//*[@data-test='password']");
    public static final By SUBMIT = By.xpath("//*[@data-test='login-button']");
    public static final By ERROR = By.xpath("//*[@data-test='error']");
    public static final By DISMISS = By.xpath("//*[@data-test='error-button']");
}
