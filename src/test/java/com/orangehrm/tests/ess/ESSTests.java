package com.orangehrm.tests.ess;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.data.TestDataFactory;
import com.orangehrm.flows.EmployeeFlows;
import com.orangehrm.pages.AccessDeniedPage;
import com.orangehrm.pages.EmployeeProfilePage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ESSTests extends BaseTest {

    private static final String PASSWORD = "Admin@12345";

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AccessDeniedPage accessDeniedPage;
    private EmployeeFlows employeeFlows;
    private EmployeeProfilePage employeeProfilePage;

    @BeforeMethod
    public void setUpEss() {
        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        accessDeniedPage = new AccessDeniedPage(driver);
        employeeFlows = new EmployeeFlows(driver);
        employeeProfilePage = new EmployeeProfilePage(driver);

        loginPage.loginAsAdmin();
    }

    @DataProvider(name = "restrictedPaths")
    public Object[][] restrictedPaths() {
        return new Object[][]{
                {"web/index.php/admin/viewSystemUsers"},
                {"web/index.php/pim/viewEmployeeList"},
                {"web/index.php/recruitment/viewCandidates"},
                {"web/index.php/maintenance/purgeEmployee"}
        };
    }

    @Test(
            dataProvider = "restrictedPaths",
            description = "TC-ESS-002 - ESS user cannot open restricted modules by URL"
    )
    public void verifyEssCannotAccessRestrictedUrl(String path) {
        String username = employeeFlows.createEmployeeWithLogin(TestDataFactory.randomFirstName(),
                TestDataFactory.randomLastName(),
                PASSWORD);

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        // Wait for login to finish before opening the restricted URL
        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "ESS user could not log in"
        );

        driver.get(ConfigReader.getProperty("baseUrl") + path);

        Assert.assertEquals(
                accessDeniedPage.getMessage(),
                "Credential Required",
                "ESS user was not denied access to " + path
        );
    }


    @Test(description = "TC-ESS-004 - ESS user cannot open another employee's profile by URL")
    public void verifyEssCannotAccessAnotherEmployeeProfile() {

        String username = employeeFlows.createEmployeeWithLogin(TestDataFactory.randomFirstName(),
                TestDataFactory.randomLastName(),
                PASSWORD);

        // The other employee; created last so their empNumber is in the URL
        employeeFlows.createEmployeeWithoutLogin(
                TestDataFactory.randomFirstName(),
                TestDataFactory.randomLastName()
        );
        String otherEmpNumber = employeeProfilePage.getEmpNumber();

        dashboardPage.clickProfileDropdown();
        dashboardPage.clickLogout();

        Assert.assertTrue(
                loginPage.waitForLoginPage(),
                "Login page was not displayed after logout"
        );

        loginPage.login(username, PASSWORD);

        Assert.assertTrue(
                dashboardPage.isDashboardDisplayed(),
                "ESS user could not log in"
        );

        dashboardPage.clickMyInfoMenu();

        Assert.assertTrue(
                employeeProfilePage.isProfileDisplayed(),
                "ESS user's own profile did not open"
        );

        driver.get(ConfigReader.getProperty("baseUrl")
                + "web/index.php/pim/viewPersonalDetails/empNumber/" + otherEmpNumber);

        Assert.assertEquals(
                accessDeniedPage.getMessage(),
                "No Records Found",
                "ESS user was not denied access to another employee's profile"
        );
    }
}
