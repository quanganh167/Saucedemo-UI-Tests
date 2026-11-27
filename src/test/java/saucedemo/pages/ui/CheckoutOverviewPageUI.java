package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class CheckoutOverviewPageUI {
    private CheckoutOverviewPageUI() {}

    public static final By SUBTOTAL = By.xpath("//*[@data-test='subtotal-label']");
    public static final By TAX = By.xpath("//*[@data-test='tax-label']");
    public static final By TOTAL = By.xpath("//*[@data-test='total-label']");
    public static final By PAYMENT = By.xpath("//*[@data-test='payment-info-value']");
    public static final By SHIPPING = By.xpath("//*[@data-test='shipping-info-value']");
    public static final By FINISH = By.xpath("//*[@data-test='finish']");
    public static final By CANCEL = By.xpath("//*[@data-test='cancel']");
}
