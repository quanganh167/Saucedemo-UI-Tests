package saucedemo.page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static saucedemo.pages.ui.CheckoutInformationPageUI.*;

public final class CheckoutInformationPage extends BasePage {
    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    public void fill(String firstName, String lastName, String postalCode) {
        enter(FIRST_NAME, firstName);
        enter(LAST_NAME, lastName);
        enter(POSTAL_CODE, postalCode);
    }

    public void correct(String field, String value) {
        By locator = switch (field) {
            case "FirstName" -> FIRST_NAME;
            case "LastName" -> LAST_NAME;
            case "PostalCode" -> POSTAL_CODE;
            default -> throw new IllegalArgumentException("Trường checkout không hợp lệ: " + field);
        };
        enter(locator, value);
    }

    public List<String> values() {
        return List.of(visible(FIRST_NAME).getDomProperty("value"), visible(LAST_NAME).getDomProperty("value"),
                visible(POSTAL_CODE).getDomProperty("value"));
    }

    public void next() {
        click(CONTINUE);
    }

    public void cancel() {
        click(CANCEL);
        awaitPath("/cart.html");
    }

    public String error() {
        return visible(ERROR).getText();
    }

    public void dismiss() {
        click(DISMISS);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(ERROR));
    }
}