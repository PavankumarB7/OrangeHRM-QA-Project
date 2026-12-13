package com.orangehrm.tests.supervisor;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.flows.EmployeeFlows;
import com.orangehrm.pages.AccessDeniedPage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.EmployeeProfilePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.PIMPage;
import com.orangehrm.pages.ReportToPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

import org.testng.annotations.Test;

public class SupervisorTests extends BaseTest {

    private static final String PASSWORD = "Admin@12345";

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private ReportToPage reportToPage;
    private EmployeeFlows employeeFlows;
    private PIMPage pimPage;
    private EmployeeListPage employeeListPage;
    private AccessDeniedPage accessDeniedPage;
    private EmployeeProfilePage employeeProfilePage;

    @BeforeMethod
    public void setUpSupervisor() {
        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        reportToPage = new ReportToPage(driver);
        employeeFlows = new EmployeeFlows(driver);
        pimPage = new PIMPage(driver);
        employeeListPage = new EmployeeListPage(driver);
        accessDeniedPage = new AccessDeniedPage(driver);
        employeeProfilePage = new EmployeeProfilePage(driver);

        loginPage.loginAsAdmin();
    }

    @Test(description = "TC-ESS-SUP-001 - Supervisor can access only the Employee List under PIM")
    public void verifySupervisorPimAccess() {
        String username = createSupervisorWithSubordinate(uniqueLastName());

        logOutAdminAndLogInAs(username);

        dashboardPage.clickPIMMenu();

        // Checked first: the tab bar must be loaded before checking what is missing
        Assert.assertTrue(
                pimPage.isEmployeeListTabDisplayed(),
                "Employee List tab was not displayed"
        );

        Assert.assertFalse(
                pimPage.isConfigurationTabDisplayed(),
                "Configuration tab should be hidden from a Supervisor"
        );

        Assert.assertFalse(
                pimPage.isAddEmployeeTabDisplayed(),
                "Add Employee tab should be hidden from a Supervisor"
        );

        Assert.assertFalse(
                pimPage.isReportsTabDisplayed(),
                "Reports tab should be hidden from a Supervisor"
        );
    }

    @Test(description = "TC-ESS-SUP-002 - Supervisor can see only assigned subordinates")
    public void verifySupervisorSubordinateVisibility() {
        String nonSubordinateLastName = uniqueLastName();
        String subordinateLastName = uniqueLastName();

        employeeFlows.createEmployeeWithoutLogin(
                TestDataFactory.randomFirstName(),
                nonSubordinateLastName
        );

        String username = createSupervisorWithSubordinate(subordinateLastName);

        logOutAdminAndLogInAs(username);

        dashboardPage.clickPIMMenu();

        Assert.assertTrue(
                employeeListPage.isEmployeeDisplayed(subordinateLastName),
                "Subordinate was not listed by default"
        );

        Assert.assertEquals(
                employeeListPage.getRecordsFoundText(),
                "(1) Record Found",
                "Supervisor should see only the subordinate"
        );

        employeeListPage.searchByEmployeeName(nonSubordinateLastName);

        Assert.assertTrue(
                employeeListPage.isNoRecordsFoundDisplayed(),
                "Non-subordinate should not be found"
        );

        // Searched second: the row reappearing proves the search really refreshes the list
        employeeListPage.searchByEmployeeName(subordinateLastName);

        Assert.assertTrue(
                employeeListPage.isEmployeeDisplayed(subordinateLastName),
                "Subordinate was not found by search"
        );
    }

    @Test(description = "TC-ESS-SUP-006 - Supervisor cannot open a non-subordinate's profile by URL")
    public void verifySupervisorCannotAccessNonSubordinateProfile() {
        employeeFlows.createEmployeeWithoutLogin(
                TestDataFactory.randomFirstName(),
                TestDataFactory.randomLastName()
        );
        String nonSubordinateEmpNumber = employeeProfilePage.getEmpNumber();

        String username = createSupervisorWithSubordinate(uniqueLastName());

        // The helper ends on the subordinate's record, so this is their number
        String subordinateEmpNumber = employeeProfilePage.getEmpNumber();

        logOutAdminAndLogInAs(username);

        driver.get(ConfigReader.getProperty("baseUrl")
                + "web/index.php/pim/viewPersonalDetails/empNumber/" + subordinateEmpNumber);

        Assert.assertTrue(
                employeeProfilePage.isProfileDisplayed(),
                "Supervisor could not open the subordinate's profile"
        );

        driver.get(ConfigReader.getProperty("baseUrl")
                + "web/index.php/pim/viewPersonalDetails/empNumber/" + nonSubordinateEmpNumber);

        Assert.assertEquals(
                accessDeniedPage.getMessage(),
                "No Records Found",
                "Supervisor was not denied access to the non-subordinate's profile"
        );
    }

    @DataProvider(name = "restrictedUrls")
    public Object[][] restrictedUrls() {
        return new Object[][]{
                {"web/index.php/admin/viewSystemUsers"},
                {"web/index.php/recruitment/viewCandidates"},
                {"web/index.php/maintenance/purgeEmployee"},
                {"web/index.php/pim/addEmployee"}
        };
    }

    @Test(
            dataProvider = "restrictedUrls",
            description = "TC-ESS-SUP-004, 007 - Supervisor cannot open restricted URLs"
    )
    public void verifySupervisorRestrictedUrlAccess(String path) {
        String username = createSupervisorWithSubordinate(uniqueLastName());

        logOutAdminAndLogInAs(username);

        driver.get(ConfigReader.getProperty("baseUrl") + path);

        Assert.assertEquals(
                accessDeniedPage.getMessage(),
                "Credential Required",
                "Supervisor was able to open " + path
        );
    }

    private void logOutAdminAndLogInAs(String username) {
        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "Supervisor could not log in"
        );
    }

    private String uniqueLastName() {
        return TestDataFactory.randomLastName() + TestDataFactory.generateUniqueNumber();
    }

    // Returns the supervisor's username
    private String createSupervisorWithSubordinate(String subordinateLastName) {
        String firstName = TestDataFactory.randomFirstName();
        // The number keeps the autocomplete match unique
        String lastName = uniqueLastName();

        String username = employeeFlows.createEmployeeWithLogin(firstName, lastName, PASSWORD);

        // Created last so the browser is on the subordinate's profile
        employeeFlows.createEmployeeWithoutLogin(
                TestDataFactory.randomFirstName(),
                subordinateLastName
        );

        reportToPage.openReportToTab();
        reportToPage.addDirectSupervisor(firstName + " " + lastName);

        Assert.assertTrue(
                reportToPage.isSuccessToastDisplayed(),
                "Supervisor was not assigned to the subordinate"
        );

        return username;
    }
}