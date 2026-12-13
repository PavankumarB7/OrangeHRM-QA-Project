package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ReportToPage {

    private final WebDriverWait wait;

    // Locators
    private final By reportToTab = By.xpath(
            "//a[contains(@href, '/pim/viewReportToDetails')]"
    );

    private final By addSupervisorButton = By.xpath(
            "//h6[normalize-space()='Assigned Supervisors']/following-sibling::button[normalize-space()='Add']"
    );

    private final By nameField = By.xpath(
            "//label[normalize-space()='Name']/../following-sibling::div//input"
    );

    private final By reportingMethodDropdown = By.xpath(
            "//label[normalize-space()='Reporting Method']/../following-sibling::div//div[contains(@class,'oxd-select-text-input')]"
    );

    private final By directOption = By.xpath(
            "//div[@role='listbox']//div[@role='option']/span[normalize-space()='Direct']"
    );

    private final By saveButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Save']"
    );

    private final By successToast = By.xpath(
            "//p[normalize-space()='Successfully Saved']"
    );

    private final By formLoader = By.className(
            "oxd-form-loader"
    );

    // Constructor
    public ReportToPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Navigation
    public void openReportToTab() {
        clickWhenReady(reportToTab);
    }

    // Supervisor assignment
    public void addDirectSupervisor(String supervisorName) {
        clickWhenReady(addSupervisorButton);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(nameField)
        ).sendKeys(supervisorName);

        // The list shows "Searching...." first, so wait for the option with the actual name
        By matchingOption = By.xpath(
                "//div[@role='listbox']//div[@role='option'][contains(normalize-space(),'" + supervisorName + "')]"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(matchingOption)
        ).click();

        clickWhenReady(reportingMethodDropdown);

        wait.until(
                ExpectedConditions.elementToBeClickable(directOption)
        ).click();

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(successToast)
        );

        clickWhenReady(saveButton);
    }

    // Success message verification
    public boolean isSuccessToastDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(successToast)
        ).isDisplayed();
    }

    // The form loader covers the page and would intercept the click
    private void clickWhenReady(By locator) {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(formLoader)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        ).click();
    }
}