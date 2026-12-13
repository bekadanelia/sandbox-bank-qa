package io.github.bekadanelia.sandboxbank.api;

import io.qameta.allure.Step;
import io.restassured.path.json.JsonPath;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * A fresh customer for one test. Every test makes its own, so tests never share data
 * and can run in parallel.
 */
public final class TestCustomer {

    public static final String PASSWORD = "Secret#123";

    public final String email;
    public final String fullName;
    public final String token;
    public final BankApi api;

    private TestCustomer(String email, String fullName, String token) {
        this.email = email;
        this.fullName = fullName;
        this.token = token;
        this.api = BankApi.withToken(token);
    }

    @Step("Register a new customer and log in")
    public static TestCustomer create() {
        String email = "qa-" + UUID.randomUUID() + "@example.com";
        String fullName = "Test Customer";
        BankApi.anonymous().register(email, fullName, PASSWORD).then().statusCode(201);
        String token = BankApi.anonymous().login(email, PASSWORD)
                .then().statusCode(200)
                .extract().path("accessToken");
        return new TestCustomer(email, fullName, token);
    }

    /** Logs the same customer in again, like a second device or a second person on a joint account. */
    public TestCustomer secondSession() {
        String newToken = BankApi.anonymous().login(email, PASSWORD)
                .then().statusCode(200)
                .extract().path("accessToken");
        return new TestCustomer(email, fullName, newToken);
    }

    @Step("Open a {currency} account")
    public Account openAccount(String currency) {
        JsonPath json = api.openAccount(currency).then().statusCode(201).extract().jsonPath();
        return new Account(json.getString("id"), json.getString("number"), currency);
    }

    @Step("Open a {currency} account with {amount}")
    public Account accountWithBalance(String currency, String amount) {
        Account account = openAccount(currency);
        api.deposit(account.id(), amount).then().statusCode(201);
        return account;
    }

    public BigDecimal balance(Account account) {
        String balance = api.getAccount(account.id()).then().statusCode(200).extract().path("balance");
        return new BigDecimal(balance);
    }

    /** The fields of an account that tests need. */
    public record Account(String id, String number, String currency) {
    }
}
