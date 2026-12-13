package com.orangehrm.flows;

import com.orangehrm.data.TestDataFactory;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.EmployeeProfilePage;
import com.orangehrm.pages.PIMPage;
import org.openqa.selenium.WebDriver;

public class EmployeeFlows {

    private final DashboardPage dashboardPage;
    private final PIMPage pimPage;
    private final AddEmployeePage addEmployeePage;
    private final EmployeeProfilePage employeeProfilePage;

    public EmployeeFlows(WebDriver driver) {
        this.dashboardPage = new DashboardPage(driver);
        this.pimPage = new PIMPage(driver);
        this.addEmployeePage = new AddEmployeePage(driver);
        this.employeeProfilePage = new EmployeeProfilePage(driver);
    }

    // Create Login Details stays OFF by default, so the employee has no user account
    public String createEmployeeWithoutLogin(String firstName, String lastName) {

        dashboardPage.clickPIMMenu();
        pimPage.clickAddEmployee();

        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterLastName(lastName);

        // Auto-generated IDs can already exist on the shared demo site
        addEmployeePage.enterEmployeeId(TestDataFactory.generateEmployeeId());

        addEmployeePage.clickSave();

        // Leaving before the profile page loads can cancel the save
        if (!employeeProfilePage.isEmployeeProfilePageDisplayed()) {
            throw new IllegalStateException("Employee was not saved: " + firstName + " " + lastName);
        }

        return firstName + " " + lastName;
    }

    // Create Login Details gives the new account the ESS role by default
    public String createEmployeeWithLogin(String firstName, String lastName, String password) {
        String username = "essuser" + TestDataFactory.generateUniqueNumber();

        dashboardPage.clickPIMMenu();
        pimPage.clickAddEmployee();

        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterLastName(lastName);

        // Auto-generated IDs can already exist on the shared demo site
        addEmployeePage.enterEmployeeId(TestDataFactory.generateEmployeeId());

        addEmployeePage.enableCreateLoginDetails();
        addEmployeePage.enterLoginDetails(username, password);
        addEmployeePage.clickSave();

        // Leaving before the profile page loads can cancel the save
        if (!employeeProfilePage.isEmployeeProfilePageDisplayed()) {
            throw new IllegalStateException("Employee was not saved: " + username);
        }

        return username;
    }
}