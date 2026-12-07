# OrangeHRM UI Automation · Java + Selenium 4 + TestNG

[![UI Tests](https://github.com/Sarveshmane850/orangehrm-selenium-automation/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/Sarveshmane850/orangehrm-selenium-automation/actions/workflows/ui-tests.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.27-43B02A)
![TestNG](https://img.shields.io/badge/TestNG-7.10-red)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)

An end-to-end UI test automation framework for **[OrangeHRM](https://opensource-demo.orangehrmlive.com)**, the open-source HR management system. It covers seven modules with **27 test cases (32 runs including data-driven cases)** and runs headless in GitHub Actions on every push, with an HTML report and a screenshot of every test.

> Built as a portfolio project to show how I design maintainable test automation: clean page objects, explicit waits, data-driven tests, parallel runs, and CI that produces reports a reviewer can actually read.

---

## Highlights

- **Page Object Model with reusable components**: side menu, top bar and a column-aware `DataTable` shared across modules.
- **No `Thread.sleep`, no implicit waits.** Every interaction uses explicit waits and understands OrangeHRM's loading spinners.
- **Thread-safe parallel execution** with `ThreadLocal` WebDriver (two test classes run at a time in regression).
- **Data-driven tests** from JSON files (invalid logins, employee records): add cases without touching code.
- **Config precedence:** `-D` JVM property → environment variable → `config.properties`. Switch browser, headless mode or URL from the command line or CI.
- **Rich reporting:** Extent Spark HTML report with steps, categories, environment info, and an embedded end-of-test screenshot for every test (or failures only, via `screenshot.mode`). PNG copies and Log4j2 logs are kept as CI artifacts.
- **Self-cleaning, independent tests:** a fresh browser per test, and unique generated data so tests never clash on the shared demo site.
- **Retry for flaky infrastructure:** one automatic retry absorbs the public demo server's occasional slowness (configurable).
- **Cross-browser:** Chrome, Firefox and Edge, with drivers resolved automatically by Selenium Manager.
- **CI/CD:** GitHub Actions on push, pull request, weekday schedule and manual trigger (choose the suite and browser).

## Test coverage

| Module | What is verified | Tests |
|---|---|---|
| **Login** | Valid login, 4 data-driven invalid logins (incl. SQL-injection string), required-field validation, logout, protected-page redirect | 5 (8 runs) |
| **Forgot password** | Reset request reaches the outcome screen, cancel flow, required username | 3 |
| **Dashboard** | Core widgets, all modules in side menu, live menu search, signed-in user | 4 |
| **PIM** | Add employee, data-driven employee creation, mandatory-name validation, search by Id, update personal details (persisted after reload), delete employee | 6 (8 runs) |
| **Admin** | Search user by username, filter by role, "No Records Found" for unknown user, module routing | 4 |
| **Leave** | Leave List and sub-menus, search summary, Assign Leave validation | 3 |
| **My Info** | All profile tabs, pre-filled details | 2 |

`smoke.xml` runs 8 critical tests (one per area) in about 2 minutes; `regression.xml` runs everything.

## Architecture

```mermaid
flowchart LR
    subgraph Tests["src/test (what to verify)"]
        T[Test classes] --> BT[BaseTest<br/>browser per test]
        T --> DP[DataProviders<br/>JSON test data]
        L[TestListener<br/>RetryTransformer]
    end
    subgraph Framework["src/main (how to do it)"]
        P[Page objects] --> BP[BasePage<br/>waits · loader · helpers]
        P --> C[Components<br/>SideMenu · TopBar · DataTable]
        BT --> DF[DriverFactory + DriverManager<br/>ThreadLocal WebDriver]
        CR[ConfigReader] --> DF
        L --> R[ExtentManager<br/>HTML report + screenshots]
    end
    T --> P
    DF --> B[(Chrome / Firefox / Edge)]
    B --> APP[[OrangeHRM demo]]
```

Tests only express intent (`loginAsAdmin().goToPim().clickAdd().fill(employee).save()`). Locators and waits live in page objects, so a UI change is fixed in one place.

## Project structure

```
src
├── main/java/com/sarveshmane/orangehrm
│   ├── config/        ConfigReader (property → env → file)
│   ├── driver/        DriverFactory, DriverManager (ThreadLocal)
│   ├── models/        Employee (record)
│   ├── pages/         BasePage, AppPage, Login, ForgotPassword, Dashboard,
│   │   │              PIM list / add / details, Admin users, Leave list, Assign leave
│   │   └── components/ SideMenu, TopBar, DataTable
│   ├── reporting/     ExtentManager, ExtentTestManager
│   └── utils/         RandomData, JsonDataReader, ScreenshotUtils
├── main/resources     config.properties, log4j2.xml
├── test/java/com/sarveshmane/orangehrm
│   ├── base/          BaseTest
│   ├── dataproviders/ TestDataProviders
│   ├── listeners/     TestListener, RetryAnalyzer, RetryTransformer
│   └── tests/         Login, ForgotPassword, Dashboard, Pim, Admin, Leave, MyInfo
└── test/resources
    ├── suites/        regression.xml, smoke.xml
    └── testdata/      invalid-logins.json, employees.json
```

## Getting started

**Prerequisites:** JDK 17+, Maven 3.9+, and Chrome, Firefox or Edge installed.

```bash
git clone https://github.com/Sarveshmane850/orangehrm-selenium-automation.git
cd orangehrm-selenium-automation

mvn test                                  # full regression in Chrome (visible browser)
mvn test -Dsuite=smoke.xml                # quick smoke run
mvn test -Dheadless=true                  # headless
mvn test -Dbrowser=firefox                # cross-browser
mvn test -Dtest=PimTests                  # a single class
```

Any key in `config.properties` can be overridden the same way, for example `-Dexplicit.wait=30` or `-Dretry.count=0`.

## Reports

After a run, open **`reports/OrangeHRM-Test-Report.html`**. It contains:

- pass/fail per test with the steps performed (e.g. *"Search employees by Id: 512345678"*),
- grouping by `smoke` / `regression` tags and environment details,
- an embedded screenshot of the browser at the end of every test, showing the failure point when a test fails. Set `screenshot.mode=failure` (or `-Dscreenshot.mode=failure`) to keep only failure screenshots.

Screenshots are also saved under `reports/screenshots/`, and the full log is in `logs/automation.log`. In GitHub Actions, all three are uploaded as the **test-report** artifact, and the run summary shows a pass/fail table.

## Design decisions

| Decision | Why |
|---|---|
| Explicit waits plus a loader-aware `waitForLoader()` | OrangeHRM is a Vue SPA that renders asynchronously; fixed sleeps are slow and flaky |
| Keyboard select-all + delete instead of `clear()` | OrangeHRM's inputs don't reliably react to `WebElement.clear()` |
| Unique generated employee IDs | The demo is shared by thousands of users, so tests must not depend on existing data |
| Read-only Admin tests | Avoids changing shared system users on a public demo |
| Label-based locators (`inputByLabel("Employee Id")`) | More readable and more stable than positional XPath |
| One retry by default | Separates real regressions from a slow public server; set `retry.count=0` to disable |

## Note on the demo site

Tests run against OrangeHRM's **public demo** using the credentials it publishes on its login page (`Admin` / `admin123`). The demo is reset periodically and shared by many people, so an occasional failure can come from the environment rather than the framework. That's what the retry and the screenshots are for.

## Author

**Sarvesh Mane**, QA Automation Engineer · AI Engineer
[Portfolio](https://sarveshmane850.github.io) · [LinkedIn](https://www.linkedin.com/in/sarvesh-mane-734834358) · [GitHub](https://github.com/Sarveshmane850)
