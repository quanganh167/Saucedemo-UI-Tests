package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class CartPageUI {
    private CartPageUI() {}

    public static final By CONTINUE = By.xpath("//*[@data-test='continue-shopping']");
    public static final By CHECKOUT = By.xpath("//*[@data-test='checkout']");
}
