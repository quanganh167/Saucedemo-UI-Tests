package saucedemo.page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import saucedemo.pages.ui.CommonUI;
import saucedemo.pages.ui.OrderRowsUI;

import java.math.BigDecimal;
import java.util.List;

import static saucedemo.pages.ui.InventoryPageUI.*;

public final class InventoryPage extends BasePage {
    public record Item(String name, BigDecimal price) {}

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public void awaitCatalog() {
        awaitPath("/inventory.html");
        visible(GRID);
    }

    public List<Item> items() {
        visible(GRID);
        return driver.findElements(CARD).stream().map(card -> new Item(
                card.findElement(OrderRowsUI.NAME).getText(),
                dollars(card.findElement(OrderRowsUI.PRICE).getText()))).toList();
    }

    public void sort(String mode) {
        new Select(visible(SORT)).selectByValue(mode);
        wait.until(browser -> mode.equals(selectedSort()));
    }

    public String selectedSort() {
        return visible(SORT).getDomProperty("value");
    }

    private WebElement card(String name) {
        return driver.findElements(CARD).stream()
                .filter(item -> item.findElement(OrderRowsUI.NAME).getText().equals(name))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm: " + name));
    }

    public String actionLabel(String name) {
        return card(name).findElement(OrderRowsUI.BUTTON).getText();
    }

    public void setSelected(String name, boolean selected) {
        WebElement button = card(name).findElement(OrderRowsUI.BUTTON);
        String expected = selected ? "Remove" : "Add to cart";
        if (!button.getText().equals(expected)) {
            button.click();
        }
        wait.until(browser -> expected.equals(actionLabel(name)));
    }

    public void openDetails(String name) {
        card(name).findElement(OrderRowsUI.NAME).click();
        wait.until(browser -> path().equals("/inventory-item.html"));
    }

    public void logout() {
        click(CommonUI.MENU_TOGGLE);
        click(CommonUI.LOGOUT);
        awaitPath("/");
    }
}