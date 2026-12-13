package io.github.bekadanelia.sandboxbank.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.ui.BaseUiTest;
import io.github.bekadanelia.sandboxbank.ui.pages.DashboardPage;
import io.github.bekadanelia.sandboxbank.ui.pages.LoginPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("Sign in")
@Test(groups = "ui")
public class LoginUiTest extends BaseUiTest {

    public void customerSignsInAndSeesTheirName() {
        TestCustomer customer = TestCustomer.create();

        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        assertThat(dashboard.customerName()).isEqualTo(customer.fullName);
    }

    public void wrongPasswordShowsAnError() {
        TestCustomer customer = TestCustomer.create();

        LoginPage login = new LoginPage(driver()).submit(customer.email, "Wrong#123");

        assertThat(login.alertText()).isEqualTo("Email or password is incorrect.");
    }

    public void emptyEmailIsCaughtBeforeSending() {
        LoginPage login = new LoginPage(driver()).submit("", "Secret#123");

        assertThat(login.emailError()).isEqualTo("Enter your email");
    }

    public void signOutReturnsToTheSignInPage() {
        TestCustomer customer = TestCustomer.create();
        DashboardPage dashboard = new LoginPage(driver()).signIn(customer.email, TestCustomer.PASSWORD);

        dashboard.signOut();

        assertThat(driver().getCurrentUrl()).endsWith("#/login");
    }
}
