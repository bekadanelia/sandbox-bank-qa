package io.github.bekadanelia.sandboxbank.api;

import static io.restassured.RestAssured.given;

import io.github.bekadanelia.sandboxbank.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import java.util.UUID;

/**
 * Every call to the bank API in one place. Methods return the raw Response,
 * so each test decides which status code and body it expects.
 */
public final class BankApi {

    private final String token;

    private BankApi(String token) {
        this.token = token;
    }

    /** For calls that need no login, such as registration. */
    public static BankApi anonymous() {
        return new BankApi(null);
    }

    public static BankApi withToken(String token) {
        return new BankApi(token);
    }

    private RequestSpecification request() {
        RequestSpecification spec = given()
                .baseUri(Config.baseUrl())
                .basePath("/api/v1")
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured());
        return token == null ? spec : spec.auth().oauth2(token);
    }

    public Response register(String email, String fullName, String password) {
        return request().body(Map.of("email", email, "fullName", fullName, "password", password))
                .post("/customers");
    }

    public Response login(String email, String password) {
        return request().body(Map.of("email", email, "password", password)).post("/auth/login");
    }

    public Response openAccount(String currency) {
        return request().body(Map.of("currency", currency)).post("/accounts");
    }

    public Response getAccount(String accountId) {
        return request().get("/accounts/{id}", accountId);
    }

    public Response deposit(String accountId, String amount) {
        return request().header("Idempotency-Key", newKey())
                .body(Map.of("amount", amount))
                .post("/accounts/{id}/deposits", accountId);
    }

    public Response transfer(String sourceAccountId, String targetAccountNumber, String amount) {
        return transfer(newKey(), Map.of(
                "sourceAccountId", sourceAccountId,
                "targetAccountNumber", targetAccountNumber,
                "amount", amount));
    }

    /** Lets a test send any body and choose the idempotency key, for validation and retry tests. */
    public Response transfer(String idempotencyKey, Map<String, ?> body) {
        RequestSpecification spec = request().body(body);
        if (idempotencyKey != null) {
            spec.header("Idempotency-Key", idempotencyKey);
        }
        return spec.post("/transfers");
    }

    public Response fxRates() {
        return request().get("/fx-rates");
    }

    public static String newKey() {
        return UUID.randomUUID().toString();
    }
}
