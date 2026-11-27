package saucedemo.page;

import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

import static saucedemo.pages.ui.CheckoutOverviewPageUI.*;

public final class CheckoutOverviewPage extends OrderListPage {
    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public BigDecimal subtotal() {
        return dollars(visible(SUBTOTAL).getText());
    }

    public BigDecimal tax() {
        return dollars(visible(TAX).getText());
    }

    public BigDecimal total() {
        return dollars(visible(TOTAL).getText());
    }

    public String payment() {
        return visible(PAYMENT).getText();
    }

    public String shipping() {
        return visible(SHIPPING).getText();
    }

    public void cancel() {
        click(CANCEL);
        awaitPath("/inventory.html");
    }

    public void finish() {
        click(FINISH);
        awaitPath("/checkout-complete.html");
    }
}