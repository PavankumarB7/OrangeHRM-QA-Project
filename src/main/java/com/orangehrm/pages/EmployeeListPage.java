package com.orangehrm.pages;

import java.time.Duration;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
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

        // Enter Employee ID
        WebElement field = wait.until(
                ExpectedConditions.elementToBeClickable(employeeIdSearchField)
        );

        field.sendKeys(employeeId);

        // Click Search
        clickSearch();

        // Wait until the employee row is displayed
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
}