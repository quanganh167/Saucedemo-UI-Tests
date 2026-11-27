package saucedemo.page;

import org.openqa.selenium.WebDriver;

import static saucedemo.pages.ui.CheckoutCompletePageUI.*;

public final class CheckoutCompletePage extends BasePage {
    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public String message() {
        return visible(CONFIRMATION).getText();
    }

    public String dispatch() {
        return visible(DISPATCH).getText();
    }

    public void backHome() {
        click(BACK_HOME);
        awaitPath("/inventory.html");
    }
}