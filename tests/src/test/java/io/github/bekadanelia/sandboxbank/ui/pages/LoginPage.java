package io.github.bekadanelia.sandboxbank.ui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By HEADING = By.id("login-title");
    private static final By EMAIL = By.id("login-email");
    private static final By PASSWORD = By.id("login-password");
    private static final By SIGN_IN = By.cssSelector("#login-form button[type='submit']");
    private static final By CREATE_ACCOUNT_LINK = By.cssSelector("#view-login a[href='#/register']");
    private static final By ALERT = By.id("alert");
    private static final By EMAIL_ERROR = By.cssSelector("#login-form [data-error-for='email']");

    public LoginPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
    }

    @Step("Sign in as {email}")
    public DashboardPage signIn(String email, String password) {
        submit(email, password);
        return new DashboardPage(driver);
    }

    @Step("Submit the sign in form")
    public LoginPage submit(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(SIGN_IN);
        return this;
    }

    @Step("Go to registration")
    public RegistrationPage goToRegistration() {
        click(CREATE_ACCOUNT_LINK);
        return new RegistrationPage(driver);
    }

    public String alertText() {
        return waitForAnyText(ALERT);
    }

    public String emailError() {
        return waitForAnyText(EMAIL_ERROR);
    }
}
