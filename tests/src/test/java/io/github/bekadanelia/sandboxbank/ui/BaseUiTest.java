package io.github.bekadanelia.sandboxbank.ui;

import io.github.bekadanelia.sandboxbank.config.Config;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Opens a fresh browser before each UI test and closes it after. Failed tests get a screenshot. */
public abstract class BaseUiTest {

    /** The browser of the current thread. */
    protected WebDriver driver() {
        return DriverFactory.driver();
    }

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        DriverFactory.start().get(Config.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (!result.isSuccess() && DriverFactory.driver() != null) {
            byte[] png = ((TakesScreenshot) DriverFactory.driver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot", "image/png", new ByteArrayInputStream(png), ".png");
        }
        DriverFactory.quit();
    }
}
