package saucedemo.page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import saucedemo.pages.ui.CommonUI;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By selector) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(selector));
    }

    protected void click(By selector) {
        wait.until(ExpectedConditions.elementToBeClickable(selector)).click();
    }

    protected void enter(By selector, String text) {
        WebElement field = visible(selector);
        field.clear();
        if (!text.isEmpty()) {
            field.sendKeys(text);
        }
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public void awaitPath(String expectedPath) {
        wait.until(browser -> path().equals(expectedPath));
    }

    public String title() {
        return visible(CommonUI.TITLE).getText();
    }

    public boolean hasCartBadge() {
        return driver.findElements(CommonUI.CART_BADGE).stream().anyMatch(WebElement::isDisplayed);
    }

    public int cartCount() {
        return hasCartBadge() ? Integer.parseInt(visible(CommonUI.CART_BADGE).getText()) : 0;
    }

    public void openCart() {
        click(CommonUI.CART_LINK);
        awaitPath("/cart.html");
    }

    protected BigDecimal dollars(String text) {
        return new BigDecimal(text.substring(text.indexOf('$') + 1).strip());
    }
}