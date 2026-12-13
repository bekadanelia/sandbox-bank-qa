package io.github.bekadanelia.sandboxbank.ui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegistrationPage extends BasePage {

    private static final By HEADING = By.id("register-title");
    private static final By NAME = By.id("register-name");
    private static final By EMAIL = By.id("register-email");
    private static final By PASSWORD = By.id("register-password");
    private static final By CREATE = By.cssSelector("#register-form button[type='submit']");

    public RegistrationPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
    }

    @Step("Register as {fullName}")
    public DashboardPage register(String fullName, String email, String password) {
        type(NAME, fullName);
        type(EMAIL, email);
        type(PASSWORD, password);
        click(CREATE);
        return new DashboardPage(driver);
    }
}
