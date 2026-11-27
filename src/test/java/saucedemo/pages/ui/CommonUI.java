package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class CommonUI {
    private CommonUI() {}

    public static final By TITLE = By.xpath("//*[@data-test='title']");
    public static final By CART_LINK = By.xpath("//*[@data-test='shopping-cart-link']");
    public static final By CART_BADGE = By.xpath("//*[@data-test='shopping-cart-badge']");
    public static final By MENU_TOGGLE = By.xpath("//button[@id='react-burger-menu-btn']");
    public static final By LOGOUT = By.xpath("//*[@data-test='logout-sidebar-link']");
}
