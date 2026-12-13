package io.github.bekadanelia.sandboxbank.tests.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import io.github.bekadanelia.sandboxbank.api.BankApi;
import io.github.bekadanelia.sandboxbank.api.TestCustomer;
import io.qameta.allure.Feature;
import java.util.UUID;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Feature("Registration and login")
@Test(groups = "api")
public class AuthApiTest {

    private static String newEmail() {
        return "qa-" + UUID.randomUUID() + "@example.com";
    }

    public void registrationReturns201AndNeverThePassword() {
        BankApi.anonymous().register(newEmail(), "Nino Beridze", "Secret#123")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("fullName", equalTo("Nino Beridze"))
                .body("password", nullValue())
                .body("passwordHash", nullValue());
    }

    public void sameEmailCannotRegisterTwice() {
        String email = newEmail();
        BankApi.anonymous().register(email, "First Person", "Secret#123").then().statusCode(201);

        BankApi.anonymous().register(email.toUpperCase(), "Second Person", "Secret#123")
                .then()
                .statusCode(409)
                .body("code", equalTo("EMAIL_ALREADY_REGISTERED"));
    }

    public void loginReturnsABearerToken() {
        TestCustomer customer = TestCustomer.create();

        BankApi.anonymous().login(customer.email, TestCustomer.PASSWORD)
                .then()
                .statusCode(200)
                .body("tokenType", equalTo("Bearer"))
                .body("accessToken", notNullValue());
    }

    public void wrongPasswordIsRejectedWith401() {
        TestCustomer customer = TestCustomer.create();

        BankApi.anonymous().login(customer.email, "Wrong#123")
                .then()
                .statusCode(401)
                .body("code", equalTo("INVALID_CREDENTIALS"));
    }

    public void accountsNeedAToken() {
        BankApi.anonymous().openAccount("GEL")
                .then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    @DataProvider
    public Object[][] invalidRegistrations() {
        return new Object[][] {
                {"not-an-email", "Nino Beridze", "Secret#123", "email"},
                {newEmail(), "N", "Secret#123", "fullName"},
                {newEmail(), "Nino Beridze", "short", "password"},
        };
    }

    @Test(dataProvider = "invalidRegistrations")
    public void invalidRegistrationReturns400WithTheField(String email, String name, String password, String field) {
        BankApi.anonymous().register(email, name, password)
                .then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", hasItem(field));
    }
}
