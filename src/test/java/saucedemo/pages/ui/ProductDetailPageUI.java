package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class ProductDetailPageUI {
    private ProductDetailPageUI() {}

    public static final By NAME = By.xpath("//*[@data-test='inventory-item-name']");
    public static final By PRICE = By.xpath("//*[@data-test='inventory-item-price']");
    public static final By ADD = By.xpath("//*[@data-test='add-to-cart']");
    public static final By REMOVE = By.xpath("//*[@data-test='remove']");
    public static final By BACK = By.xpath("//*[@data-test='back-to-products']");
}
