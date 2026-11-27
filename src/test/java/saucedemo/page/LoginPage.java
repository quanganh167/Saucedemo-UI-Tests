package saucedemo.page;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static saucedemo.pages.ui.LoginPageUI.*;

public final class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterUsername(String username) {
        enter(USERNAME, username);
    }

    public void enterPassword(String password) {
        enter(PASSWORD, password);
    }

    public void submit(String username, String password, boolean useEnter) {
        enterUsername(username);
        enterPassword(password);
        if (useEnter) {
            visible(PASSWORD).sendKeys(Keys.ENTER);
        } else {
            click(SUBMIT);
        }
    }

    public String passwordType() {
        return visible(PASSWORD).getDomProperty("type");
    }

    public String username() {
        return visible(USERNAME).getDomProperty("value");
    }

    public boolean controlsEnabled() {
        return visible(USERNAME).isEnabled() && visible(PASSWORD).isEnabled() && visible(SUBMIT).isEnabled();
    }

    public String error() {
        return visible(ERROR).getText();
    }

    public boolean hasError() {
        return driver.findElements(ERROR).stream().anyMatch(WebElement::isDisplayed);
    }

    public void dismissError() {
        click(DISMISS);
        wait.until(browser -> !hasError());
    }
}