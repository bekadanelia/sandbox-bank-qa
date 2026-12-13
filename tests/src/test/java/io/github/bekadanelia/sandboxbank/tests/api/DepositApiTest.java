package io.github.bekadanelia.sandboxbank.tests.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Feature("Deposits")
@Test(groups = "api")
public class DepositApiTest {

    public void depositAddsMoneyToTheAccount() {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.openAccount("GEL");

        customer.api.deposit(account.id(), "250.50")
                .then()
                .statusCode(201)
                .body("type", equalTo("DEPOSIT"))
                .body("status", equalTo("COMPLETED"))
                .body("targetAmount", equalTo("250.50"));

        assertThat(customer.balance(account)).isEqualByComparingTo("250.50");
    }

    @DataProvider
    public Object[][] invalidAmounts() {
        return new Object[][] {{"0"}, {"-5.00"}, {"10.999"}, {"ten"}, {""}};
    }

    @Test(dataProvider = "invalidAmounts")
    public void invalidAmountReturns400(String amount) {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.openAccount("GEL");

        customer.api.deposit(account.id(), amount)
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", hasItem("amount"));

        assertThat(customer.balance(account)).isEqualByComparingTo("0");
    }

    public void depositOverTheLimitIsRejected() {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.openAccount("GEL");

        customer.api.deposit(account.id(), "100000.01")
                .then()
                .statusCode(422)
                .body("code", equalTo("LIMIT_EXCEEDED"));
    }
}
