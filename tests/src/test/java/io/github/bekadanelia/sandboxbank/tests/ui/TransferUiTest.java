package io.github.bekadanelia.sandboxbank.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.github.bekadanelia.sandboxbank.ui.BaseUiTest;
import io.github.bekadanelia.sandboxbank.ui.pages.DashboardPage;
import io.github.bekadanelia.sandboxbank.ui.pages.LoginPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

/** Test data is prepared through the API, which is fast. Only the behaviour under test goes through the browser. */
@Feature("Transfers")
@Test(groups = "ui")
public class TransferUiTest extends BaseUiTest {

    public void transferUpdatesBothBalances() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "250.00");
        Account target = customer.openAccount("GEL");
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.transfer(source.id(), target.number(), "60.00");

        dashboard.waitForBalance(source.id(), "190.00");
        dashboard.waitForBalance(target.id(), "60.00");
        assertThat(dashboard.notice()).isEqualTo("Transfer completed. 60.00 GEL sent.");
    }

    public void conversionShowsTheRateUsed() {
        TestCustomer customer = TestCustomer.create();
        Account gel = customer.accountWithBalance("GEL", "100.00");
        Account usd = customer.openAccount("USD");
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.transfer(gel.id(), usd.number(), "100.00");

        dashboard.waitForBalance(usd.id(), "37.00");
        assertThat(dashboard.notice())
                .isEqualTo("Transfer completed. 100.00 GEL sent, 37.00 USD received at rate 0.370000.");
    }

    public void notEnoughMoneyShowsAnErrorAndKeepsTheBalance() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "10.00");
        Account target = customer.openAccount("GEL");
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.transfer(source.id(), target.number(), "500.00");

        assertThat(dashboard.alert())
                .isEqualTo("Transfer rejected. The source account does not have enough funds.");
        dashboard.waitForBalance(source.id(), "10.00");
    }

    public void invalidAmountIsCaughtBeforeSending() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "10.00");
        Account target = customer.openAccount("GEL");
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.transfer(source.id(), target.number(), "12.345");

        assertThat(dashboard.transferAmountError()).isEqualTo("Enter an amount such as 25.00");
    }
}
