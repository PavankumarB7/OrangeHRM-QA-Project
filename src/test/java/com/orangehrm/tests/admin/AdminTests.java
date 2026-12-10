package com.orangehrm.tests.admin;
import com.orangehrm.data.TestDataFactory;

import com.orangehrm.base.BaseTest;
import com.orangehrm.flows.EmployeeFlows;
import com.orangehrm.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AdminTests extends BaseTest {

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AdminPage adminPage;
    private AddUserPage addUserPage;
    private EmployeeFlows employeeFlows;

    @BeforeMethod
    public void setUpAdmin() {

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        adminPage = new AdminPage(driver);
        addUserPage = new AddUserPage(driver);
        employeeFlows = new EmployeeFlows(driver);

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
            dataProvider = "userRoles",
            description = "TC-ADMIN-001/002 - Create Admin and ESS users for an employee without login details"
    )
    public void verifyAdminCanCreateUserForEmployeeWithoutLogin(String role, boolean adminMenuExpected) {

        String uniqueNumber = TestDataFactory.generateUniqueNumber();
        String username = role+ "user" + uniqueNumber;
        String password = "Admin@12345";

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
        addUserPage.enterLoginDetails(username, password);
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

        loginPage.login(username, password);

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
}