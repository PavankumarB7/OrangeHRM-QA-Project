
package com.orangehrm.base;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {

        String browser = ConfigReader.getProperty("browser");
        String url = ConfigReader.getProperty("baseUrl");

        if (browser.equalsIgnoreCase("chrome")) {
            driver = new ChromeDriver();
        }

        driver.manage().window().maximize();
        driver.get(url);

        try {
            waitForLoginForm();
        } catch (TimeoutException firstAttempt) {
            // Demo site occasionally serves a blank page; reload once before failing
            driver.get(url);

            try {
                waitForLoginForm();
            } catch (TimeoutException secondAttempt) {
                captureScreenshot("setup-failure");
                throw secondAttempt;
            }
        }
    }

    private void waitForLoginForm() {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                ExpectedConditions.visibilityOfElementLocated(By.name("username"))
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        if (driver != null) {
            if (result.getStatus() == ITestResult.FAILURE
                    || result.getStatus() == ITestResult.SKIP) {
                captureScreenshot(result.getName());
            }

            driver.quit();
        }
    }

    // Captures screenshot and page source on failure
    private void captureScreenshot(String name) {

        try {
            // Ensure screenshots directory exists
            Files.createDirectories(Paths.get("screenshots"));

            // Diagnostic information
            System.out.println("URL: " + driver.getCurrentUrl());
            System.out.println("Title: " + driver.getTitle());
            System.out.println("Username elements: " +
                    driver.findElements(By.name("username")).size());

            // Generate timestamp for unique filenames
            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

            // Capture screenshot
            File screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            Path screenshotPath = Paths.get(
                    "screenshots", name + "-" + timestamp + ".png"
            );

            Files.copy(
                    screenshot.toPath(),
                    screenshotPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Screenshot saved: " + screenshotPath);

            // Capture page source
            Path pageSourcePath = Paths.get(
                    "screenshots", name + "-" + timestamp + ".html"
            );

            String pageSource = driver.getPageSource();

            Files.writeString(
                    pageSourcePath,
                    pageSource != null ? pageSource : ""
            );

            System.out.println("Page source saved: " + pageSourcePath);

        } catch (Exception e) {
            System.out.println("Failure evidence capture failed: " + e.getMessage());
        }
    }


}
