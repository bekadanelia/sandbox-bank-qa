package io.github.bekadanelia.sandboxbank.tests.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;

import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("Accounts")
@Test(groups = "api")
public class AccountApiTest {

    public void newAccountStartsEmptyAndActive() {
        TestCustomer customer = TestCustomer.create();

        customer.api.openAccount("GEL")
                .then()
                .statusCode(201)
                .body("currency", equalTo("GEL"))
                .body("balance", equalTo("0.00"))
                .body("status", equalTo("ACTIVE"))
                .body("number", matchesPattern("GE\\d{2}ZZ\\d{16}"));
    }

    public void unsupportedCurrencyReturns400() {
        TestCustomer customer = TestCustomer.create();

        customer.api.openAccount("BTC")
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", hasItem("currency"));
    }

    public void sixthAccountIsRefused() {
        TestCustomer customer = TestCustomer.create();
        for (int i = 0; i < 5; i++) {
            customer.openAccount("GEL");
        }

        customer.api.openAccount("GEL")
                .then()
                .statusCode(422)
                .body("code", equalTo("ACCOUNT_LIMIT_REACHED"));
    }

    public void customerCannotSeeSomeoneElsesAccount() {
        Account othersAccount = TestCustomer.create().openAccount("GEL");
        TestCustomer intruder = TestCustomer.create();

        intruder.api.getAccount(othersAccount.id())
                .then()
                .statusCode(404)
                .body("code", equalTo("ACCOUNT_NOT_FOUND"));
    }
}
