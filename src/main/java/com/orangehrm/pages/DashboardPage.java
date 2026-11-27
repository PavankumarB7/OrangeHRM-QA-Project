
package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class DashboardPage {

    WebDriver driver;

    // Locator
    By dashboardHeading = By.cssSelector(
            ".oxd-topbar-header-breadcrumb-module"
    );

    // Constructor
    public DashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    // Validation method
    public boolean isDashboardDisplayed() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(dashboardHeading)
        ).isDisplayed();
    }
}
