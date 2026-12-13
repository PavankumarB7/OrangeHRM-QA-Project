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
    private final WebDriverWait wait;

    // Locators
    private final By successToast = By.xpath(
            "//p[normalize-space()='Successfully Saved']"
    );

    private final By employeeIdField = By.xpath(
            "//div[contains(@class,'oxd-input-group')]" +
                    "[.//label[normalize-space()='Employee Id']]//input"
    );

    private final By firstNameField = By.name("firstName");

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
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Page verification
    public boolean isEmployeeProfilePageDisplayed() {
        return wait.until(
                ExpectedConditions.urlContains(pimEmployeeProfileUrl)
        );
    }

    public void enterMiddleName(String middleName) {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(middleNameField)
        );

        field.sendKeys(middleName);
    }

    public String getMiddleName() {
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
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(successToast)
        ).isDisplayed();
    }

    // Updated message verification
    public boolean isUpdatedToastDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(updatedToast)
        ).isDisplayed();
    }

    public void clickSavePersonalDetails() {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(savePersonalDetailsButton)
        ).click();
    }

    // Get Employee ID from profile
    public String getEmployeeId() {
        return wait.until(d -> {
            String value = d.findElement(employeeIdField)
                    .getDomProperty("value");

            return value != null && !value.isBlank() ? value : null;
        });
    }

    // Wait for expected Employee ID to load
    public void waitForEmployeeId(String expectedEmployeeId) {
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

    public boolean isProfileDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField))
                .isDisplayed();
    }

    public String getEmpNumber() {
        wait.until(ExpectedConditions.urlContains("/empNumber/"));

        String url = driver.getCurrentUrl();
        return url.substring(url.lastIndexOf('/') + 1);
    }

}