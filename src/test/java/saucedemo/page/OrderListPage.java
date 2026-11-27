package saucedemo.page;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

import static saucedemo.pages.ui.OrderRowsUI.*;

public abstract class OrderListPage extends BasePage {
    public record Line(String name, BigDecimal price, int quantity) {}

    protected OrderListPage(WebDriver driver) {
        super(driver);
    }

    public List<Line> lines() {
        visible(saucedemo.pages.ui.CommonUI.TITLE);
        return driver.findElements(ROW).stream().map(row -> new Line(
                row.findElement(NAME).getText(),
                dollars(row.findElement(PRICE).getText()),
                Integer.parseInt(row.findElement(QUANTITY).getText()))).toList();
    }

    protected WebElement line(String name) {
        return driver.findElements(ROW).stream()
                .filter(row -> row.findElement(NAME).getText().equals(name))
                .findFirst().orElseThrow(() -> new IllegalStateException("Giỏ không có sản phẩm " + name));
    }
}