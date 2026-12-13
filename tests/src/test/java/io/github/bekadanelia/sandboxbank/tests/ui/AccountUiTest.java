package io.github.bekadanelia.sandboxbank.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.github.bekadanelia.sandboxbank.ui.BaseUiTest;
import io.github.bekadanelia.sandboxbank.ui.pages.DashboardPage;
import io.github.bekadanelia.sandboxbank.ui.pages.LoginPage;
import io.qameta.allure.Feature;
import java.util.UUID;
import org.testng.annotations.Test;

@Feature("Accounts")
@Test(groups = "ui")
public class AccountUiTest extends BaseUiTest {

    public void newCustomerRegistersAndOpensAnAccount() {
        String email = "qa-" + UUID.randomUUID() + "@example.com";

        DashboardPage dashboard = new LoginPage(driver())
                .goToRegistration()
                .register("Giorgi Kapanadze", email, "Secret#123")
                .openAccount("USD");

        assertThat(dashboard.notice()).matches("Account GE\\d{2}ZZ\\d{16} \\(USD\\) is open\\.");
        assertThat(dashboard.customerName()).isEqualTo("Giorgi Kapanadze");
    }

    public void addingFundsUpdatesTheBalance() {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.openAccount("GEL");
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.addFunds(account.id(), "1250.50");

        dashboard.waitForBalance(account.id(), "1,250.50");
        assertThat(dashboard.notice()).isEqualTo("Funds added. 1,250.50 GEL received.");
    }
}
