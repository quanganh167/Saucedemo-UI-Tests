package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class CheckoutCompletePageUI {
    private CheckoutCompletePageUI() {}

    public static final By CONFIRMATION = By.xpath("//*[@data-test='complete-header']");
    public static final By DISPATCH = By.xpath("//*[@data-test='complete-text']");
    public static final By BACK_HOME = By.xpath("//*[@data-test='back-to-products']");
}
