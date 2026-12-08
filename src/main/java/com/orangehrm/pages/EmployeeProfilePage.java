package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class EmployeeProfilePage {

    private final WebDriver driver;

    // Locators
    private final By successToast = By.xpath(
            "//p[normalize-space()='Successfully Saved']"
    );

    private final By employeeIdField = By.xpath(
            "//div[contains(@class,'oxd-input-group')]" +
                    "[.//label[normalize-space()='Employee Id']]//input"
    );

    private final By middleNameField = By.name("middleName");

    private final By updatedToast = By.xpath(
            "//p[normalize-space()='Successfully Updated']"
    );

    private final By formLoader = By.cssSelector(".oxd-form-loader");

    private final By savePersonalDetailsButton = By.xpath(
            "//input[@name='middleName']/ancestor::form//button[@type='submit']"
    );

    // Configuration
    private final String pimEmployeeProfileUrl =
            ConfigReader.getProperty("pimEmployeeProfileUrl");

    // Constructor
    public EmployeeProfilePage(WebDriver driver) {
        this.driver = driver;
    }

    // Page verification
    public boolean isEmployeeProfilePageDisplayed() {
        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(10)
        );

        return wait.until(
                ExpectedConditions.urlContains(pimEmployeeProfileUrl)
        );
    }

    public void enterMiddleName(String middleName) {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(middleNameField)
        );

        field.sendKeys(middleName);
    }

    public String getMiddleName() {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(middleNameField)
        );

        return field.getDomProperty("value");
    }

    // Success message verification
    public boolean isSuccessToastDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(successToast)
        ).isDisplayed();
    }

    // Updated message verification
    public boolean isUpdatedToastDisplayed() {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(updatedToast)
        ).isDisplayed();
    }

    public void clickSavePersonalDetails() {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(savePersonalDetailsButton)
        ).click();
    }

    // Get Employee ID from profile
    public String getEmployeeId() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(d -> {
            String value = d.findElement(employeeIdField)
                    .getDomProperty("value");

            return value != null && !value.isBlank() ? value : null;
        });
    }

    // Wait for expected Employee ID to load
    public void waitForEmployeeId(String expectedEmployeeId) {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        wait.until(
                ExpectedConditions.attributeToBe(
                        employeeIdField,
                        "value",
                        expectedEmployeeId
                )
        );
    }

    // Verify Middle Name matches expected value
    public boolean isMiddleNameEqualTo(String expectedValue) {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        try {
            return wait.until(
                    ExpectedConditions.attributeToBe(
                            middleNameField,
                            "value",
                            expectedValue
                    )
            );
        } catch (TimeoutException e) {
            return false;
        }
    }

}