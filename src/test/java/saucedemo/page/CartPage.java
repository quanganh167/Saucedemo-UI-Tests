package saucedemo.page;

import org.openqa.selenium.WebDriver;
import saucedemo.pages.ui.OrderRowsUI;

import static saucedemo.pages.ui.CartPageUI.*;

public final class CartPage extends OrderListPage {
    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean navigationEnabled() {
        return visible(CONTINUE).isEnabled() && visible(CHECKOUT).isEnabled();
    }

    public String removeLabel(String name) {
        return line(name).findElement(OrderRowsUI.BUTTON).getText();
    }

    public void remove(String name) {
        line(name).findElement(OrderRowsUI.BUTTON).click();
        wait.until(browser -> lines().stream().noneMatch(row -> row.name().equals(name)));
    }

    public void openProduct(String name) {
        line(name).findElement(OrderRowsUI.NAME).click();
        awaitPath("/inventory-item.html");
    }

    public void continueShopping() {
        click(CONTINUE);
        awaitPath("/inventory.html");
    }

    public void startCheckout() {
        click(CHECKOUT);
        awaitPath("/checkout-step-one.html");
    }

    public void reload() {
        driver.navigate().refresh();
        title();
    }
}