package io.github.bekadanelia.sandboxbank.ui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The page a signed in customer sees: accounts table and the transfer, add funds and open account forms. */
public class DashboardPage extends BasePage {

    private static final By HEADING = By.id("dashboard-title");
    private static final By CUSTOMER_NAME = By.id("customer-name");
    private static final By NOTICE = By.id("notice");
    private static final By ALERT = By.id("alert");
    private static final By SIGN_OUT = By.id("sign-out");

    private static final By OPEN_CURRENCY = By.id("open-account-currency");
    private static final By OPEN_BUTTON = By.cssSelector("#open-account-form button[type='submit']");

    private static final By DEPOSIT_ACCOUNT = By.id("deposit-account");
    private static final By DEPOSIT_AMOUNT = By.id("deposit-amount");
    private static final By DEPOSIT_BUTTON = By.cssSelector("#deposit-form button[type='submit']");

    private static final By TRANSFER_SOURCE = By.id("transfer-source");
    private static final By TRANSFER_TARGET = By.id("transfer-target");
    private static final By TRANSFER_AMOUNT = By.id("transfer-amount");
    private static final By TRANSFER_BUTTON = By.cssSelector("#transfer-form button[type='submit']");
    private static final By TRANSFER_AMOUNT_ERROR = By.cssSelector("#transfer-form [data-error-for='amount']");

    public DashboardPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
    }

    public String customerName() {
        return waitForAnyText(CUSTOMER_NAME);
    }

    /** Waits for the green confirmation message and returns it. */
    public String notice() {
        return waitForAnyText(NOTICE);
    }

    /** Waits for the red error message and returns it. */
    public String alert() {
        return waitForAnyText(ALERT);
    }

    public String transferAmountError() {
        return waitForAnyText(TRANSFER_AMOUNT_ERROR);
    }

    /** Waits until the balance of the account shows the expected amount. */
    public String waitForBalance(String accountId, String expected) {
        return waitForText(balanceCell(accountId), expected);
    }

    @Step("Open a {currency} account")
    public DashboardPage openAccount(String currency) {
        choose(OPEN_CURRENCY, currency);
        click(OPEN_BUTTON);
        return this;
    }

    @Step("Add {amount} to the account")
    public DashboardPage addFunds(String accountId, String amount) {
        choose(DEPOSIT_ACCOUNT, accountId);
        type(DEPOSIT_AMOUNT, amount);
        click(DEPOSIT_BUTTON);
        return this;
    }

    @Step("Send {amount} to {targetNumber}")
    public DashboardPage transfer(String sourceAccountId, String targetNumber, String amount) {
        choose(TRANSFER_SOURCE, sourceAccountId);
        type(TRANSFER_TARGET, targetNumber);
        type(TRANSFER_AMOUNT, amount);
        click(TRANSFER_BUTTON);
        return this;
    }

    @Step("Sign out")
    public LoginPage signOut() {
        click(SIGN_OUT);
        return new LoginPage(driver);
    }

    private static By balanceCell(String accountId) {
        return By.cssSelector("tr[data-account-id='" + accountId + "'] [data-testid='balance']");
    }
}
