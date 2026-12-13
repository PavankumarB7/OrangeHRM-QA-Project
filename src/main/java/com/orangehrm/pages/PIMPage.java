package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class PIMPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By employeeListMenu = By.xpath(
            "//a[contains(@class, 'oxd-topbar-body-nav-tab-item') and normalize-space()='Employee List']"
    );

    private final By addEmployeeMenu = By.xpath(
            "//a[contains(@class, 'oxd-topbar-body-nav-tab-item') and normalize-space()='Add Employee']"
    );

    private final By configurationMenu = By.xpath(
            "//*[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Configuration']"
    );

    private final By reportsMenu = By.xpath(
            "//*[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='Reports']"
    );

    // Configuration
    private final String pimEmployeeListUrl =
            ConfigReader.getProperty("pimEmployeeListUrl");

    // Constructor
    public PIMPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // PIM page validation
    public boolean isPIMPageDisplayed() {
        try {
            return wait.until(
                    ExpectedConditions.urlContains(pimEmployeeListUrl)
            );
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Navigation methods
    public void clickEmployeeList() {
        wait.until(
                ExpectedConditions.elementToBeClickable(employeeListMenu)
        ).click();

        wait.until(
                ExpectedConditions.urlContains(pimEmployeeListUrl)
        );
    }

    public void clickAddEmployee() {
        wait.until(
                ExpectedConditions.elementToBeClickable(addEmployeeMenu)
        ).click();
    }

    // Tab visibility
    public boolean isEmployeeListTabDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(employeeListMenu)
        ).isDisplayed();
    }

    // findElements returns an empty list instead of throwing when a tab is hidden
    public boolean isConfigurationTabDisplayed() {
        return !driver.findElements(configurationMenu).isEmpty();
    }

    public boolean isAddEmployeeTabDisplayed() {
        return !driver.findElements(addEmployeeMenu).isEmpty();
    }

    public boolean isReportsTabDisplayed() {
        return !driver.findElements(reportsMenu).isEmpty();
    }
}