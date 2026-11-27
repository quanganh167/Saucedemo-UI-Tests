package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class OrderRowsUI {
    private OrderRowsUI() {}

    public static final By ROW = By.xpath("//*[@data-test='cart-list']/*[@data-test='inventory-item' or contains(concat(' ', normalize-space(@class), ' '), ' cart_item ')]");
    public static final By NAME = By.xpath(".//*[@data-test='inventory-item-name']");
    public static final By PRICE = By.xpath(".//*[@data-test='inventory-item-price']");
    public static final By QUANTITY = By.xpath(".//*[@data-test='item-quantity']");
    public static final By BUTTON = By.xpath(".//button[starts-with(@data-test, 'add-to-cart') or starts-with(@data-test, 'remove')]");
}
