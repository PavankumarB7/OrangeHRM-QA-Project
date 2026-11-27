package com.orangehrm.tests.login;

import com.orangehrm.base.BaseTest;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.DashboardPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;


import java.time.Duration;

public class LoginTests extends BaseTest {

    @Test
    public void verifyLoginWithValidCredentials() {

        // Create Page Objects
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        // Enter valid credentials
        loginPage.enterUsername("Admin");
        loginPage.enterPassword("admin123");
        loginPage.clickLogin();

        // Wait until Dashboard URL is loaded
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlContains("dashboard"));

        // Verify successful login
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"),
                "User was not redirected to Dashboard");

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard heading is not displayed");
    }

    @Test(dataProvider = "invalidLoginData")
    public void verifyLoginWithInvalidCredentials(
            String username, String password) {

        // Create Page Object
        LoginPage loginPage = new LoginPage(driver);

        // Enter test credentials
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        // Verify invalid credentials message is displayed
        Assert.assertTrue(loginPage.isInvalidCredentialsMessageDisplayed(),
                "Invalid credentials message was not displayed");

        // Verify message text
        Assert.assertEquals(loginPage.getInvalidCredentialsMessageText(),
                "Invalid credentials",
                "Unexpected error message text");

        // Verify user remains on the Login page
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "User did not remain on the Login page");
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {

        return new Object[][] {
                {"InvalidUser123", "WrongPass@123"},
                {"InvalidUser", "admin123"},
                {"Admin", "WrongPassword"}
        };
    }

    @Test
    public void verifyLoginWithEmptyFields() {

        LoginPage loginPage = new LoginPage(driver);

        // Leave both fields empty and click Login
        loginPage.clickLogin();

        // Username validation
        Assert.assertTrue(loginPage.isUsernameRequiredMessageDisplayed(),
                "Username Required message was not displayed");
        Assert.assertEquals(loginPage.getUsernameRequiredMessageText(),
                "Required",
                "Unexpected Username validation text");

        // Password validation
        Assert.assertTrue(loginPage.isPasswordRequiredMessageDisplayed(),
                "Password Required message was not displayed");
        Assert.assertEquals(loginPage.getPasswordRequiredMessageText(),
                "Required",
                "Unexpected Password validation text");

        // User remains on the Login page
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "User did not remain on the Login page");
    }


}
