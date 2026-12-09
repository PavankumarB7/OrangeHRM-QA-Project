package com.orangehrm.pages;

import java.time.Duration;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class EmployeeListPage {

    private final WebDriver driver;

    // Locators

    // Employee List page locators
    private final By employeeIdSearchField =
            By.xpath("//label[normalize-space()='Employee Id']/following::input[1]");

    private final By searchButton =
            By.xpath("//button[@type='submit' and normalize-space()='Search']");

    // Search result locators
    private final By recordsFoundLabel =
            By.xpath("//span[contains(normalize-space(),'Record') and contains(normalize-space(),'Found')]");

    // Employee row locator
    private By getEmployeeRow(String employeeId) {
        return By.xpath(
                "//div[contains(@class,'oxd-table-card')]" +
                        "[.//div[normalize-space()='" + employeeId + "']]"
        );
    }

    // Edit button locator
    private By getEditButton(String employeeId) {
        return By.xpath(
                "//div[contains(@class,'oxd-table-card')]" +
                        "[.//div[normalize-space()='" + employeeId + "']]" +
                        "//button[.//i[contains(@class,'bi-pencil-fill')]]"
        );
    }

    // Delete button locator
    private By getDeleteButton(String employeeId) {
        return By.xpath(
                "//div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-table-card ')]" +
                        "[.//*[normalize-space()='" + employeeId + "']]" +
                        "//button[.//i[contains(@class,'bi-trash')]]"
        );
    }

    // Delete confirmation locator
    private final By confirmDeleteButton =
            By.xpath(
                    "//div[contains(@class,'oxd-dialog-sheet')]" +
                            "//button[normalize-space()='Yes, Delete']"
            );

    // Successfully Deleted toast message locator
    private final By successfullyDeletedToast =
            By.xpath("//div[contains(@class,'oxd-toast--success')]//p[normalize-space()='Successfully Deleted']");

    // No Records Found message locator
    private final By noRecordsFoundMessage =
            By.xpath("//div[contains(@class,'orangehrm-horizontal-padding')]//span[normalize-space()='No Records Found']");

    // Configuration
    private final String pimEmployeeListUrl =
            ConfigReader.getProperty("pimEmployeeListUrl");

    // Constructor
    public EmployeeListPage(WebDriver driver) {
        this.driver = driver;
    }

    // Page verification methods
    public boolean isEmployeeListPageDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.urlContains(pimEmployeeListUrl)
        );
    }

    // Search methods
    public void clickSearch() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(searchButton)
        ).click();
    }

    public void searchByEmployeeId(String employeeId) {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        // Initial list has loaded once the record count label is visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(recordsFoundLabel));

        // Enter Employee ID
        WebElement field = wait.until(
                ExpectedConditions.elementToBeClickable(employeeIdSearchField)
        );

        field.sendKeys(employeeId);

        wait.until(ExpectedConditions.attributeToBe(employeeIdSearchField, "value", employeeId));

        // Click Search
        clickSearch();

        // Wait until the employee row is displayed
        wait.until(ExpectedConditions.textToBe(recordsFoundLabel, "(1) Record Found"));

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        getEmployeeRow(employeeId)
                )
        );
    }

    // Search result methods
    public String getRecordsFoundText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        recordsFoundLabel
                )
        ).getText();
    }

    public boolean isEmployeeDisplayed(String employeeId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        getEmployeeRow(employeeId)
                )
        ).isDisplayed();
    }

    // Edit methods
    public void clickEditForEmployeeId(String employeeId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getEditButton(employeeId)
                )
        ).click();
    }

    // Delete Methods
    public void clickDeleteForEmployeeId(String employeeId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getDeleteButton(employeeId)
                )
        ).click();
    }

    public void confirmDelete() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        confirmDeleteButton
                )
        ).click();
    }

    public boolean isSuccessfullyDeletedToastDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successfullyDeletedToast)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isNoRecordsFoundDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(noRecordsFoundMessage)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }
}