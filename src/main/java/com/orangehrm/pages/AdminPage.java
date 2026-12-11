package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AdminPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By systemUsersHeading = By.xpath("//h5[normalize-space()='System Users']");

    // Add button locator
    private final By addButton = By.xpath("//div[contains(@class,'orangehrm-header')]//button[normalize-space()='Add']");

    // Search filter
    private final By usernameSearchField = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By searchButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Search']"
    );

    private final By confirmDeleteButton = By.xpath("//button[normalize-space()='Yes, Delete']");
    private final By deleteSuccessToast = By.xpath("//p[normalize-space()='Successfully Deleted']");

    // Constructor
    public AdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Page validation
    public boolean isSystemUsersPageDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(systemUsersHeading)
        ).isDisplayed();
    }

    public void clickAddButton() {
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
    }

    public void searchByUsername(String username) {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(usernameSearchField)
        ).sendKeys(username);

        wait.until(
                ExpectedConditions.elementToBeClickable(searchButton)
        ).click();
    }

    // Columns in each row: checkbox, Username, User Role, Employee Name, Status, Actions
    public String getUserRole(String username) {
        By roleCell = By.xpath(
                "//div[@role='row'][div[@role='cell'][2][normalize-space()='" + username + "']]/div[@role='cell'][3]"
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(roleCell)
        ).getText();
    }

    public String getUserStatus(String username) {
        By statusCell = By.xpath(
                "//div[@role='row'][div[@role='cell'][2][normalize-space()='" + username + "']]/div[@role='cell'][5]"
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(statusCell)
        ).getText();
    }

    public void clickEditUser(String username) {
        By editButton = By.xpath("//div[@role='row'][div[@role='cell'][2][normalize-space()='" + username + "']]//button[.//i[contains(@class,'bi-pencil-fill')]]");
        wait.until(ExpectedConditions.elementToBeClickable(editButton)).click();
    }

    public void clickDeleteUser(String username) {
        By deleteButton = By.xpath("//div[@role='row'][div[@role='cell'][2][normalize-space()='" + username + "']]//button[.//i[contains(@class,'bi-trash')]]");
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton)).click();
    }

    public void confirmDelete() {
        wait.until(ExpectedConditions.elementToBeClickable(confirmDeleteButton)).click();
    }

    public boolean isDeleteSuccessToastDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(deleteSuccessToast)).isDisplayed();
    }

    // After delete the table refreshes, so wait until the user's row disappears
    public boolean isUserRemovedFromTable(String username) {
        By userRow = By.xpath("//div[@role='row'][div[@role='cell'][2][normalize-space()='" + username + "']]");
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(userRow));
    }
}