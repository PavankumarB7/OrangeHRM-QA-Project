package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class DashboardPage {

    private final WebDriver driver;

    // Locators
    private final By dashboardHeading = By.cssSelector(
            ".oxd-topbar-header-breadcrumb-module"
    );
    private final By profileDropdown = By.className(
            "oxd-userdropdown-tab"
    );
    private final By logoutLink = By.xpath(
            "//a[@class='oxd-userdropdown-link' and normalize-space()='Logout']"
    );
    private final By pimMenu = By.xpath(
            "//a[contains(@href, '/pim/viewPimModule')]"
    );

    // Constructor
    public DashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    // Dashboard validation
    public boolean isDashboardDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(dashboardHeading)
        ).isDisplayed();
    }

    // Action methods
    public void clickProfileDropdown() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(profileDropdown)
        ).click();
    }


    public void clickLogout() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(logoutLink)
        ).click();
    }

    public void clickPIMMenu() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(
                ExpectedConditions.elementToBeClickable(pimMenu)
        ).click();
    }

}
