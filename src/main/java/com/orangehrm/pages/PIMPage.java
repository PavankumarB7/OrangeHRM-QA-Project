package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class PIMPage {

    private final WebDriver driver;

    // Locators
    private final By employeeListMenu = By.xpath(
            "//a[contains(@class, 'oxd-topbar-body-nav-tab-item') and normalize-space()='Employee List']"
    );

    private final By addEmployeeMenu = By.xpath(
            "//a[contains(@class, 'oxd-topbar-body-nav-tab-item') and normalize-space()='Add Employee']"
    );

    // Constructor
    public PIMPage(WebDriver driver) {
        this.driver = driver;
    }

    // PIM page validation
    public boolean isPIMPageDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            return wait.until(
                    ExpectedConditions.urlContains("/pim/viewEmployeeList")
            );
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Navigation methods
    public void clickEmployeeList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(employeeListMenu)
        ).click();
    }

    public void clickAddEmployee() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(addEmployeeMenu)
        ).click();
    }

}