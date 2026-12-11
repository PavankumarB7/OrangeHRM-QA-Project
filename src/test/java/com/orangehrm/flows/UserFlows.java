package com.orangehrm.flows;

import com.orangehrm.data.TestDataFactory;
import com.orangehrm.pages.AddUserPage;
import com.orangehrm.pages.AdminPage;
import com.orangehrm.pages.DashboardPage;
import org.openqa.selenium.WebDriver;

public class UserFlows {
    private final DashboardPage dashboardPage;
    private final AdminPage adminPage;
    private final AddUserPage addUserPage;
    private final EmployeeFlows employeeFlows;

    public UserFlows(WebDriver driver) {
        dashboardPage = new DashboardPage(driver);
        adminPage = new AdminPage(driver);
        addUserPage = new AddUserPage(driver);
        employeeFlows = new EmployeeFlows(driver);
    }

    // Employee via PIM, login account via Admin > Add User; returns the username
    public String createEmployeeWithUserAccount(String role, String status, String password) {
        String uniqueNumber = TestDataFactory.generateUniqueNumber();
        String username = role + "user" + uniqueNumber;
        String lastName = TestDataFactory.randomLastName() + uniqueNumber;
        String employeeName = employeeFlows.createEmployeeWithoutLogin(TestDataFactory.randomFirstName(), lastName);
        dashboardPage.clickAdminMenu();
        adminPage.clickAddButton();
        addUserPage.selectUserRole(role);
        addUserPage.selectEmployeeName(employeeName);
        addUserPage.selectStatus(status);
        addUserPage.enterLoginDetails(username, password);
        addUserPage.clickSave();

        // After Save, wait for the System Users list before the test searches on it
        if (!adminPage.isSystemUsersPageDisplayed()) {
            throw new IllegalStateException("User was not created: " + username);
        }
        return username;
    }
}