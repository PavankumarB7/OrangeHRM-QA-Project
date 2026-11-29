package com.orangehrm.tests.login;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ConfigReader;
import java.io.IOException;
import com.orangehrm.pages.AdminPage;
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
        String currentUrl = driver.getCurrentUrl();

        Assert.assertTrue(currentUrl != null && currentUrl.contains("dashboard"),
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

    @Test
    public void verifySuccessfulLogout() {

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        // Login with valid credentials
        loginPage.enterUsername("Admin");
        loginPage.enterPassword("admin123");
        loginPage.clickLogin();

        // Verify Dashboard is displayed
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard was not displayed after login");

        // Logout
        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        // Verify successful logout
        Assert.assertTrue(loginPage.waitForLoginPage(),
                "User was not redirected to Login page after logout");
    }


    @Test
    public void verifyDirectUrlAccessAfterLogout() throws IOException {

        loginAndLogout();

        // Verify protected Admin URL access after logout
        driver.get(ConfigReader.getProperty("adminUrl"));

        Assert.assertTrue(new LoginPage(driver).waitForLoginPage(),
                "Direct Admin URL access after logout did not redirect to Login");
    }

    // Reusable login and logout workflow
    private void loginAndLogout() {

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        // Login
        loginPage.enterUsername("Admin");
        loginPage.enterPassword("admin123");
        loginPage.clickLogin();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Login failed, so logout behaviour cannot be tested");

        // Logout
        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        // Verify logout and Login form availability
        Assert.assertTrue(loginPage.waitForLoginPage(),
                "Logout did not redirect to the Login page");

        Assert.assertTrue(loginPage.isLoginFormDisplayed(),
                "Login form did not finish loading after logout");
    }

    @Test
    public void verifyRedirectToOriginallyRequestedPageAfterLogin() throws IOException {

        LoginPage loginPage = new LoginPage(driver);

        // Request protected Admin URL while logged out
        driver.get(ConfigReader.getProperty("adminUrl"));

        // Verify Login page and form are displayed
        Assert.assertTrue(loginPage.waitForLoginPage(),
                "User was not redirected to Login page");

        Assert.assertTrue(loginPage.isLoginFormDisplayed(),
                "Login form was not displayed after redirection");

        // Authenticate with valid credentials
        loginPage.enterUsername("Admin");
        loginPage.enterPassword("admin123");
        loginPage.clickLogin();

        // Verify redirection to originally requested Admin page
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.urlContains("admin/viewSystemUsers"));

        String currentUrl = driver.getCurrentUrl();

        Assert.assertTrue(currentUrl != null && currentUrl.contains("admin/viewSystemUsers"),
                "User was not redirected to the originally requested Admin page");

        // Verify System Users page
        AdminPage adminPage = new AdminPage(driver);

        Assert.assertTrue(adminPage.isSystemUsersPageDisplayed(),
                "System Users heading was not displayed");
    }
}
