package com.orangehrm.tests.admin;

import com.orangehrm.base.BaseTest;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.flows.EmployeeFlows;
import com.orangehrm.flows.UserFlows;
import com.orangehrm.pages.AddUserPage;
import com.orangehrm.pages.AdminPage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AdminTests extends BaseTest {
    private static final String PASSWORD = "Admin@12345";

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AdminPage adminPage;
    private AddUserPage addUserPage;
    private EmployeeFlows employeeFlows;
    private UserFlows userFlows;

    @BeforeMethod(alwaysRun = true)
    public void setUpAdmin() {

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        adminPage = new AdminPage(driver);
        addUserPage = new AddUserPage(driver);
        employeeFlows = new EmployeeFlows(driver);
        userFlows = new UserFlows(driver);

        loginPage.loginAsAdmin();
    }

    // Each row: role to create, whether that role should see the Admin menu
    @DataProvider(name = "userRoles")
    public Object[][] userRoles() {
        return new Object[][]{
                {"Admin", true},   // TC-ADMIN-001
                {"ESS", false}     // TC-ADMIN-002
        };
    }

    @Test(
            groups = "smoke",
            dataProvider = "userRoles",
            description = "TC-ADMIN-001/002 - Create Admin and ESS users for an employee without login details"
    )
    public void verifyAdminCanCreateUserForEmployeeWithoutLogin(String role, boolean adminMenuExpected) {

        String uniqueNumber = TestDataFactory.generateUniqueNumber();
        String username = role + "user" + uniqueNumber;
        String firstName = TestDataFactory.randomFirstName();

        // Number in the last name keeps the autocomplete match unique on the shared demo site
        String lastName = TestDataFactory.randomLastName() + uniqueNumber;

        String employeeName = employeeFlows.createEmployeeWithoutLogin(firstName, lastName);

        dashboardPage.clickAdminMenu();

        Assert.assertTrue(
                adminPage.isSystemUsersPageDisplayed(),
                "System Users page was not displayed"
        );

        adminPage.clickAddButton();

        addUserPage.selectUserRole(role);
        addUserPage.selectEmployeeName(employeeName);
        addUserPage.selectStatus("Enabled");
        addUserPage.enterLoginDetails(username, PASSWORD);
        addUserPage.clickSave();

        Assert.assertTrue(
                addUserPage.isSuccessToastDisplayed(),
                "Success toast was not displayed after saving the user"
        );

        // Wait for the redirect back to the list; the Add form has its own Username field
        Assert.assertTrue(
                adminPage.isSystemUsersPageDisplayed(),
                "Did not return to System Users page after saving"
        );

        adminPage.searchByUsername(username);

        Assert.assertEquals(
                adminPage.getUserRole(username),
                role,
                "User Role in System Users table did not match"
        );

        Assert.assertEquals(
                adminPage.getUserStatus(username),
                "Enabled",
                "User Status in System Users table did not match"
        );

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "New " + role + " user could not log in"
        );

        Assert.assertEquals(
                dashboardPage.isAdminMenuDisplayed(),
                adminMenuExpected,
                "Admin menu visibility is wrong for role " + role
        );
    }

    // Each row: invalid username, expected error message
    @DataProvider(name = "invalidUsernames")
    public Object[][] invalidUsernames() {
        return new Object[][]{
                {"test", "Should be at least 5 characters"},
                {"a".repeat(41), "Should not exceed 40 characters"},
                // "Admin" always exists on the demo site
                {"Admin", "Already exists"}
        };
    }

    @Test(
            dataProvider = "invalidUsernames",
            description = "TC-ADMIN-004 - Username field shows validation messages for invalid input"
    )
    public void verifyUsernameValidationMessages(String username, String expectedMessage) {

        dashboardPage.clickAdminMenu();

        Assert.assertTrue(
                adminPage.isSystemUsersPageDisplayed(),
                "System Users page was not displayed"
        );

        adminPage.clickAddButton();
        addUserPage.enterUsername(username);

        Assert.assertEquals(
                addUserPage.getUsernameErrorMessage(expectedMessage),
                expectedMessage,
                "Wrong validation message for username: " + username
        );
    }

    @Test(description = "TC-ADMIN-006 - Admin upgrades an ESS user to Admin and the user gets Admin access")
    public void verifyAdminCanUpgradeUserRoleToAdmin() {

        String username = userFlows.createEmployeeWithUserAccount("ESS", "Enabled", PASSWORD);

        adminPage.searchByUsername(username);

        Assert.assertEquals(
                adminPage.getUserRole(username),
                "ESS",
                "Starting role was wrong"
        );

        adminPage.clickEditUser(username);
        addUserPage.selectUserRole("Admin");
        addUserPage.clickSave();

        Assert.assertTrue(
                addUserPage.isUpdateSuccessToastDisplayed(),
                "Success toast was not displayed after updating the user"
        );

        Assert.assertTrue(
                adminPage.isSystemUsersPageDisplayed(),
                "Did not return to System Users page after updating"
        );

        adminPage.searchByUsername(username);

        Assert.assertEquals(
                adminPage.getUserRole(username),
                "Admin",
                "User Role was not updated in System Users table"
        );

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "Upgraded user could not log in"
        );

        Assert.assertTrue(
                dashboardPage.isAdminMenuDisplayed(),
                "Admin menu was not displayed for the upgraded user"
        );
    }

    // Each row: starting status, new status, whether the user should be able to log in
    @DataProvider(name = "statusChanges")
    public Object[][] statusChanges() {
        return new Object[][]{
                {"Disabled", "Enabled", true},   // TC-ADMIN-007
                {"Enabled", "Disabled", false}   // TC-ADMIN-008
        };
    }

    @Test(
            dataProvider = "statusChanges",
            description = "TC-ADMIN-007/008 - Admin changes user status and login follows the new status"
    )
    public void verifyAdminCanChangeUserStatus(String startStatus, String newStatus, boolean loginExpected) {

        String username = userFlows.createEmployeeWithUserAccount("ESS", startStatus, PASSWORD);

        adminPage.searchByUsername(username);

        Assert.assertEquals(
                adminPage.getUserStatus(username),
                startStatus,
                "Starting status was wrong"
        );

        adminPage.clickEditUser(username);
        addUserPage.selectStatus(newStatus);
        addUserPage.clickSave();

        Assert.assertTrue(
                addUserPage.isUpdateSuccessToastDisplayed(),
                "Success toast was not displayed after updating the user"
        );

        Assert.assertTrue(
                adminPage.isSystemUsersPageDisplayed(),
                "Did not return to System Users page after updating"
        );

        adminPage.searchByUsername(username);

        Assert.assertEquals(
                adminPage.getUserStatus(username),
                newStatus,
                "Status was not updated in System Users table"
        );

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        if (loginExpected) {
            Assert.assertTrue(
                    dashboardPage.isDashboardDisplayed(),
                    "Enabled user could not log in"
            );
        } else {
            Assert.assertEquals(
                    loginPage.getInvalidCredentialsMessageText(),
                    "Account disabled",
                    "Disabled user was not blocked"
            );
        }
    }

    @Test(description = "TC-ADMIN-012/013 - Admin deletes a user and the deleted user cannot log in")
    public void verifyAdminCanDeleteUser() {

        String username = userFlows.createEmployeeWithUserAccount("ESS", "Enabled", PASSWORD);

        adminPage.searchByUsername(username);
        adminPage.clickDeleteUser(username);
        adminPage.confirmDelete();

        Assert.assertTrue(
                adminPage.isDeleteSuccessToastDisplayed(),
                "Success toast was not displayed after deleting the user"
        );

        Assert.assertTrue(
                adminPage.isUserRemovedFromTable(username),
                "Deleted user is still displayed in System Users table"
        );

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        Assert.assertEquals(
                loginPage.getInvalidCredentialsMessageText(),
                "Invalid credentials",
                "Deleted user was not blocked from logging in"
        );

    }

}