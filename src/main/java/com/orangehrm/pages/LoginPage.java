package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;

    // Locators

    // Login form elements
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.xpath("//button[@type='submit']");

    // Authentication error message
    private final By invalidCredentialsMessage = By.xpath("//p[contains(@class,'oxd-alert-content-text')]");

    // Mandatory field validation messages
    private final By usernameRequiredMessage = By.xpath("//input[@name='username']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");
    private final By passwordRequiredMessage = By.xpath("//input[@name='password']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]");

    // Constructor
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // Actions
    public void enterUsername(String username) {
        driver.findElement(usernameField).sendKeys(username);
    }

    public void enterPassword(String password) {
        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }


    // Authentication error validation
    public boolean isInvalidCredentialsMessageDisplayed() {
        return waitForVisible(invalidCredentialsMessage).isDisplayed();
    }

    public String getInvalidCredentialsMessageText() {
        return waitForVisible(invalidCredentialsMessage).getText();
    }

    // Login page state verification
    public boolean isLoginPageDisplayed() {
        String currentUrl = driver.getCurrentUrl();
        return currentUrl != null && currentUrl.contains("auth/login");
    }

    public boolean waitForLoginPage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            return wait.until(ExpectedConditions.urlContains("auth/login"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Login form verification
    public boolean isLoginFormDisplayed() {
        return waitForVisible(usernameField).isDisplayed();
    }

    // Mandatory field validation
    public boolean isUsernameRequiredMessageDisplayed() {
        return waitForVisible(usernameRequiredMessage).isDisplayed();
    }

    public String getUsernameRequiredMessageText() {
        return waitForVisible(usernameRequiredMessage).getText();
    }

    public boolean isPasswordRequiredMessageDisplayed() {
        return waitForVisible(passwordRequiredMessage).isDisplayed();
    }

    public String getPasswordRequiredMessageText() {
        return waitForVisible(passwordRequiredMessage).getText();
    }


    // Reusable explicit wait helper
    private WebElement waitForVisible(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

}
