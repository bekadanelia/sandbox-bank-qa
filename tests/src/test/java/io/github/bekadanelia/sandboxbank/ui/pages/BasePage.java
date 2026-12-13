package io.github.bekadanelia.sandboxbank.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared helpers for page objects. Every helper waits explicitly for the condition it needs.
 * There are no implicit waits and no Thread.sleep anywhere in the suite.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // Tables are redrawn after every change, so an element can be replaced while we read it.
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Waits until the dropdown has the option, then picks it by its value. */
    protected void choose(By locator, String value) {
        wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(locator, By.cssSelector("option[value='" + value + "']")));
        new Select(visible(locator)).selectByValue(value);
    }

    /** Waits until the element shows exactly this text, then returns it. */
    protected String waitForText(By locator, String expected) {
        wait.until(ExpectedConditions.textToBe(locator, expected));
        return expected;
    }

    /** Waits until the element has any text, then returns it. */
    protected String waitForAnyText(By locator) {
        return wait.until(d -> {
            String text = d.findElement(locator).getText();
            return text.isBlank() ? null : text;
        });
    }
}
