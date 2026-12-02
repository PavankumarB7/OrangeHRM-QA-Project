package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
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
                ExpectedConditions.urlContains(
                        "/pim/viewPersonalDetails/"
                )
        );
    }

    // Success message verification
    public boolean isSuccessToastDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(successToast)
        ).isDisplayed();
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
}