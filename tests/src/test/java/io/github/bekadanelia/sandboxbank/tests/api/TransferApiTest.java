package io.github.bekadanelia.sandboxbank.tests.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import io.github.bekadanelia.sandboxbank.api.BankApi;
import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.github.bekadanelia.sandboxbank.api.TestCustomer.Account;
import io.qameta.allure.Feature;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Feature("Transfers")
@Test(groups = "api")
public class TransferApiTest {

    public void transferMovesMoneyBetweenAccounts() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "100.00");
        Account target = customer.openAccount("GEL");

        customer.api.transfer(source.id(), target.number(), "40.00")
                .then()
                .statusCode(201)
                .body("status", equalTo("COMPLETED"))
                .body("sourceAmount", equalTo("40.00"));

        assertThat(customer.balance(source)).isEqualByComparingTo("60.00");
        assertThat(customer.balance(target)).isEqualByComparingTo("40.00");
    }

    public void transferToAnotherCustomerArrives() {
        TestCustomer sender = TestCustomer.create();
        TestCustomer receiver = TestCustomer.create();
        Account source = sender.accountWithBalance("GEL", "50.00");
        Account target = receiver.openAccount("GEL");

        sender.api.transfer(source.id(), target.number(), "50.00").then().statusCode(201);

        assertThat(receiver.balance(target)).isEqualByComparingTo("50.00");
    }

    public void notEnoughMoneyIsRejectedAndNothingMoves() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "10.00");
        Account target = customer.openAccount("GEL");

        customer.api.transfer(source.id(), target.number(), "10.01")
                .then()
                .statusCode(422)
                .body("code", equalTo("INSUFFICIENT_FUNDS"));

        assertThat(customer.balance(source)).isEqualByComparingTo("10.00");
        assertThat(customer.balance(target)).isEqualByComparingTo("0.00");
    }

    @DataProvider
    public Object[][] limitBoundary() {
        // The limit for one transfer is 10000.00. Test just under, exactly on and just over it.
        return new Object[][] {{"9999.99", 201}, {"10000.00", 201}, {"10000.01", 422}};
    }

    @Test(dataProvider = "limitBoundary")
    public void transferLimitBoundary(String amount, int expectedStatus) {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "20000.00");
        Account target = customer.openAccount("GEL");

        customer.api.transfer(source.id(), target.number(), amount)
                .then()
                .statusCode(expectedStatus);
    }

    public void transferToTheSameAccountIsRejected() {
        TestCustomer customer = TestCustomer.create();
        Account account = customer.accountWithBalance("GEL", "10.00");

        customer.api.transfer(account.id(), account.number(), "1.00")
                .then()
                .statusCode(422)
                .body("code", equalTo("SAME_ACCOUNT"));
    }

    public void accountNumberWithWrongCheckDigitsReturns400() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "10.00");

        customer.api.transfer(source.id(), "GE00ZZ0000000000000001", "1.00")
                .then()
                .statusCode(400)
                .body("details.field", hasItem("targetAccountNumber"));
    }

    public void missingFieldsAreAllReportedAtOnce() {
        TestCustomer customer = TestCustomer.create();

        customer.api.transfer(BankApi.newKey(), Map.of())
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", hasItem("sourceAccountId"))
                .body("details.field", hasItem("targetAccountNumber"))
                .body("details.field", hasItem("amount"));
    }

    public void missingIdempotencyKeyReturns400() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "10.00");
        Account target = customer.openAccount("GEL");

        customer.api.transfer(null, Map.of(
                        "sourceAccountId", source.id(),
                        "targetAccountNumber", target.number(),
                        "amount", "1.00"))
                .then()
                .statusCode(400)
                .body("details.field", hasItem("Idempotency-Key"));
    }

    public void repeatedRequestWithTheSameKeyMovesMoneyOnce() {
        TestCustomer customer = TestCustomer.create();
        Account source = customer.accountWithBalance("GEL", "100.00");
        Account target = customer.openAccount("GEL");
        String key = BankApi.newKey();
        Map<String, String> body = Map.of(
                "sourceAccountId", source.id(),
                "targetAccountNumber", target.number(),
                "amount", "30.00");

        String firstId = customer.api.transfer(key, body).then().statusCode(201).extract().path("id");
        customer.api.transfer(key, body)
                .then()
                .statusCode(201)
                .header("Idempotency-Replayed", "true")
                .body("id", equalTo(firstId));

        assertThat(customer.balance(source)).isEqualByComparingTo("70.00");
    }
}
