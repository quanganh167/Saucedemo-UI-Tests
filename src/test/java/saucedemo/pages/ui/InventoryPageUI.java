package saucedemo.pages.ui;

import org.openqa.selenium.By;

public final class InventoryPageUI {
    private InventoryPageUI() {}

    public static final By GRID = By.xpath("//*[@data-test='inventory-list']");
    public static final By CARD = By.xpath("//*[@data-test='inventory-list']/descendant::*[@data-test='inventory-item']");
    public static final By SORT = By.xpath("//*[@data-test='product-sort-container']");
}
