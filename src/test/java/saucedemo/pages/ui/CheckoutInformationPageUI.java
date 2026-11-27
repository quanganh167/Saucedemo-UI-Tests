package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class CheckoutInformationPageUI {
    private CheckoutInformationPageUI() {}

    public static final By FIRST_NAME = By.xpath("//*[@data-test='firstName']");
    public static final By LAST_NAME = By.xpath("//*[@data-test='lastName']");
    public static final By POSTAL_CODE = By.xpath("//*[@data-test='postalCode']");
    public static final By CONTINUE = By.xpath("//*[@data-test='continue']");
    public static final By CANCEL = By.xpath("//*[@data-test='cancel']");
    public static final By ERROR = By.xpath("//*[@data-test='error']");
    public static final By DISMISS = By.xpath("//*[@data-test='error-button']");
}
