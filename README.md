# OrangeHRM Automation Framework

A Selenium Java UI automation project for the [OrangeHRM public demo](https://opensource-demo.orangehrmlive.com), based on manual test cases.

## Highlights

- 66 manual test cases in a QA workbook, 28 of them covered by automation
- 34 automated test executions across 5 modules
- Role-based access testing for ESS and Supervisor users
- Direct URL checks to confirm restricted pages are blocked
- Screenshot and page source saved when a test fails

## Tech Stack

- Java 21
- Selenium WebDriver 4.52.0
- TestNG 7.11.0
- Maven
- Allure Report
- IntelliJ IDEA

## Test Coverage

| Module     | Executions | Scenarios                                                                                                              |
|------------|------------|------------------------------------------------------------------------------------------------------------------------|
| Login      | 8          | Valid, invalid and empty login, logout, protected page access after logout, redirect to the requested page after login |
| PIM        | 5          | Add employee (with and without login), search by Employee ID, update middle name, delete employee                      |
| Admin      | 9          | Create Admin and ESS users, username validation, upgrade role, enable and disable users, delete user                   |
| ESS        | 5          | Blocked from restricted URLs and another employee's profile                                                            |
| Supervisor | 7          | PIM access, subordinate visibility, blocked from non-subordinate profiles and restricted URLs                          |

## Test Report

Allure report from the final full run: 34 test executions passed, and one needed a retry.

![Allure overview](docs/allure/allure-overview.png)

![Allure suites](docs/allure/allure-suites.png)

## Framework Features

- Page Object Model
- Reusable flows for test data setup
- Data-driven tests with TestNG DataProvider
- Full and smoke test suites
- Screenshot and page source capture on failure
- A failed test is retried once (timeouts and similar errors only, not failed checks)
- Allure reporting

## Project Structure

```
src/main/java/com/orangehrm
  config/     configuration reader
  pages/      page objects
src/test/java/com/orangehrm
  base/       browser setup and teardown
  data/       test data
  flows/      reusable setup steps
  listeners/  retry for failed tests
  tests/      test classes by module (login, pim, admin, ess, supervisor)
docs/
  manual-testing/  QA workbook and test plan
  screenshots/     bug evidence
  allure/          Allure report pictures
testng.xml          full suite
testng-smoke.xml    smoke suite
```

## Documentation

The manual testing work is in `docs/manual-testing`:

- `OrangeHRM_QA_Master_Workbook.xlsx`: exploration log, RBAC baseline, test scenarios, 66 test cases, bug tracker and automation traceability
- `OrangeHRM_Test_Plan_v1.0.docx`: test plan

Bug evidence is in `docs/screenshots`, and the Allure report pictures are in `docs/allure`.

GitHub cannot preview `.xlsx` or `.docx` files, so download them to open.

## How to Run

Requirements: Java 21, Maven and Google Chrome.

Two ways to run the tests: a quick smoke suite (4 test executions) or the full suite (34 test executions).

**Full suite**

```
mvn clean test
```

**Smoke suite** (4 test executions, for a quick check): in IntelliJ, right-click `testng-smoke.xml` and select **Run**.

**View the Allure report** (after running a suite):

```
mvn allure:serve
```

## Note

The tests run on a shared public demo site, so it is sometimes slow and a test can fail for timing reasons. A failed test is retried once, and retried tests are marked in the Allure report. Changed site settings (such as language) can also cause failures.