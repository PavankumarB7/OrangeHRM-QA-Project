package com.orangehrm.tests.pim;

import com.orangehrm.base.BaseTest;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.PIMPage;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.EmployeeProfilePage;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PIMTests extends BaseTest {

    private PIMPage pimPage;
    private AddEmployeePage addEmployeePage;
    private EmployeeProfilePage employeeProfilePage;

    @BeforeMethod
    public void setUpPIM() {

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = new DashboardPage(driver);

        pimPage = new PIMPage(driver);
        addEmployeePage = new AddEmployeePage(driver);
        employeeProfilePage = new EmployeeProfilePage(driver);

        // Login as Admin
        loginPage.loginAsAdmin();

        // Navigate to PIM
        dashboardPage.clickPIMMenu();

        // Verify PIM page
        Assert.assertTrue(
                pimPage.isPIMPageDisplayed(),
                "PIM Employee List page was not displayed"
        );
    }

    @Test(description = "TC-PIM-001 - Create employee with valid details")
    public void createEmployeeWithValidDetails() {

        // Navigate to Add Employee
        pimPage.clickAddEmployee();

        // Enter employee details
        addEmployeePage.enterFirstName("Victor");
        addEmployeePage.enterLastName("Doom");

        // Generate and enter a random Employee ID
        String employeeId = generateEmployeeId();
        addEmployeePage.enterEmployeeId(employeeId);

        // Save employee
        addEmployeePage.clickSave();

        // Verify success toast
        Assert.assertTrue(
                employeeProfilePage.isSuccessToastDisplayed(),
                "Success message was not displayed after saving employee"
        );

        // Verify employee profile page
        Assert.assertTrue(
                employeeProfilePage.isEmployeeProfilePageDisplayed(),
                "Employee profile page was not displayed after saving"
        );

        // Verify Employee ID
        Assert.assertEquals(
                employeeProfilePage.getEmployeeId(),
                employeeId,
                "Employee ID did not match the generated ID"
        );
    }

    // Generates an Employee ID with EMP prefix and 5–7 random digits
    private String generateEmployeeId() {

        int digits = (int) (Math.random() * 3) + 5;

        StringBuilder number = new StringBuilder();

        for (int i = 0; i < digits; i++) {
            number.append((int) (Math.random() * 10));
        }

        return "EMP" + number;
    }
}
