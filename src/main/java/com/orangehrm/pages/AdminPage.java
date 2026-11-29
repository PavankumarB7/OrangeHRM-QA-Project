package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AdminPage {

    private final WebDriver driver;

    // Locators
    private final By systemUsersHeading = By.xpath("//h5[normalize-space()='System Users']");

    // Constructor
    public AdminPage(WebDriver driver) {
        this.driver = driver;
    }

    // Page validation
    public boolean isSystemUsersPageDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(systemUsersHeading)
        ).isDisplayed();
    }
}