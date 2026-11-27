package saucedemo.page;

import org.openqa.selenium.WebDriver;
import java.math.BigDecimal;

import static saucedemo.pages.ui.ProductDetailPageUI.*;

public final class ProductDetailPage extends BasePage {
    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public String name() {
        return visible(NAME).getText();
    }

    public BigDecimal price() {
        return dollars(visible(PRICE).getText());
    }

    public void add() {
        click(ADD);
        visible(REMOVE);
    }

    public void remove() {
        click(REMOVE);
        visible(ADD);
    }

    public void backToProducts() {
        click(BACK);
        awaitPath("/inventory.html");
    }
}