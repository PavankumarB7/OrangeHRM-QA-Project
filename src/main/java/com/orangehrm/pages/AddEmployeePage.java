package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddEmployeePage {

    private final WebDriver driver;


    // Locators
    private final By firstNameField = By.cssSelector(
            "input[placeholder='First Name']"
    );

    private final By lastNameField = By.cssSelector(
            "input[placeholder='Last Name']"
    );

    private final By employeeIdField = By.xpath(
            "//label[normalize-space()='Employee Id']/following::input[1]"
    );

    private final By saveButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Save']"
    );

    private final By formLoader = By.cssSelector(
            ".oxd-form-loader"
    );


    // Constructor
    public AddEmployeePage(WebDriver driver) {
        this.driver = driver;
    }

    // Common field interaction
    private void enterText(By locator, String text) {
        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ).sendKeys(text);
    }

    // Employee details
    public void enterFirstName(String firstName) {
        enterText(firstNameField, firstName);
    }

    public void enterLastName(String lastName) {
        enterText(lastNameField, lastName);
    }

    // Employee ID
    public void enterEmployeeId(String employeeId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait for the form loader to disappear
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        // Wait until Employee ID field is clickable
        WebElement field = wait.until(
                ExpectedConditions.elementToBeClickable(employeeIdField)
        );

        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(employeeId);
    }

    // Form actions
    public void clickSave() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait for form loader to disappear
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        // Wait for Save button to become clickable
        wait.until(
                ExpectedConditions.elementToBeClickable(saveButton)
        ).click();
    }

}
