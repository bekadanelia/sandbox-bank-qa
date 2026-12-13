package io.github.bekadanelia.sandboxbank.ui;

import io.github.bekadanelia.sandboxbank.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * One WebDriver per thread. TestNG runs UI test classes in parallel, and a ThreadLocal makes
 * sure two tests never drive the same browser.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver start() {
        ChromeOptions options = new ChromeOptions();
        if (Config.flag("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900", "--disable-search-engine-choice-screen");
        // Selenium Manager finds or downloads a matching Chrome and driver by itself.
        WebDriver driver = new ChromeDriver(options);
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver driver() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
