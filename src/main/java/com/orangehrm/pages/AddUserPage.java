package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddUserPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By userRoleDropdown = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]"
    );

    private final By statusDropdown = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]"
    );

    private final By employeeNameField = By.xpath(
            "//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By usernameField = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By usernameErrorMessage = By.xpath("//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");

    private final By passwordField = By.xpath(
            "//label[normalize-space()='Password']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By confirmPasswordField = By.xpath(
            "//label[normalize-space()='Confirm Password']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By saveButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Save']"
    );

    private final By successToast = By.xpath(
            "//p[normalize-space()='Successfully Saved']"
    );

    private final By updateSuccessToast = By.xpath("//p[normalize-space()='Successfully Updated']");

    private final By formLoader = By.xpath("//div[contains(@class,'oxd-form-loader')]");

    // Constructor
    public AddUserPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Dropdowns
    public void selectUserRole(String role) {
        selectDropdownOption(userRoleDropdown, role);
    }

    public void selectStatus(String status) {
        selectDropdownOption(statusDropdown, status);
    }

    // Employee Name autocomplete
    public void selectEmployeeName(String employeeName) {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(employeeNameField)
        ).sendKeys(employeeName);

        // The list shows "Searching...." first, so wait for the option with the actual name
        By matchingOption = By.xpath(
                "//div[@role='listbox']//div[@role='option'][contains(normalize-space(),'" + employeeName + "')]"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(matchingOption)
        ).click();
    }

    // Text fields
    public void enterUsername(String username) {
        enterText(usernameField, username);
    }

    // "Already exists" shows only after a server check
    public String getUsernameErrorMessage(String expectedMessage) {
        wait.until(ExpectedConditions.textToBe(usernameErrorMessage, expectedMessage));
        return driver.findElement(usernameErrorMessage).getText();
    }

    public void enterLoginDetails(String username, String password) {
        enterUsername(username);
        enterText(passwordField, password);
        enterText(confirmPasswordField, password);
    }

    // Form actions
    public void clickSave() {
        wait.until(
                ExpectedConditions.elementToBeClickable(saveButton)
        ).click();
    }

    // Success message verification
    public boolean isSuccessToastDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(successToast)
        ).isDisplayed();
    }

    public boolean isUpdateSuccessToastDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(updateSuccessToast)
        ).isDisplayed();
    }

    // Common helpers
    private void enterText(By locator, String text) {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ).sendKeys(text);
    }

    // OrangeHRM dropdowns are custom divs, not <select>, so Selenium's Select class won't work
    private void selectDropdownOption(By dropdown, String optionText) {
        // The Edit form shows a loader while it fills in the user's current data
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(dropdown)
        ).click();

        By option = By.xpath(
                "//div[@role='listbox']//span[normalize-space()='" + optionText + "']"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(option)
        ).click();
    }
}