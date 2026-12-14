# OrangeHRM Selenium TestNG Automation Framework

[![CI](https://github.com/Madhan369/orangehrm-selenium-testng/actions/workflows/ci.yml/badge.svg)](https://github.com/Madhan369/orangehrm-selenium-testng/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Selenium](https://img.shields.io/badge/Selenium-4.54.0-43B02A?logo=selenium&logoColor=white)](https://www.selenium.dev/)
[![TestNG](https://img.shields.io/badge/TestNG-7.10.2-red)](https://testng.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![ExtentReports](https://img.shields.io/badge/ExtentReports-5.1.2-1F6FEB)](https://www.extentreports.com/)
[![Apache POI](https://img.shields.io/badge/Apache%20POI-5.5.1-D22128)](https://poi.apache.org/)

A production-grade, thread-safe Test Automation Framework for **OrangeHRM** built with **Java 17**, **Selenium WebDriver 4.54.0**, **TestNG 7.10.2**, **ExtentReports 5.1.2**, and **Apache POI 5.5.1** using the **Page Object Model (POM)** architecture.

---

## Prerequisites
- **Java JDK 17+**
- **Apache Maven 3.8+**
- **Supported Browser:** Microsoft Edge (default), Google Chrome, or Mozilla Firefox installed locally (*WebDriver binaries are resolved automatically by Selenium Manager*).

---

## Features
- **Page Object Model (POM):** Clean encapsulation of locators and semantic user actions across `BasePage`, `LoginPage`, `DashboardPage`, `PimPage`, `AdminPage`, `AddUserPage`, `AddEmployeePage`, `EmployeeProfilePage`, `LeavePage`, `RecruitmentPage`, `MyInfoPage`, `DirectoryPage`, and `BuzzPage`.
- **Thread Safety & Parallel Execution:** `ThreadLocal<WebDriver>` and `ThreadLocal<ExtentTest>` supporting parallel classes (`parallel="classes"`, `thread-count="2"`), serialized WebDriver startup (`DRIVER_INIT_LOCK` + retry on `SessionNotCreatedException` / navigation timeout), and atomic sequence-numbered screenshots.
- **Robust Synchronization:** Explicit `WebDriverWait` with dynamic `.oxd-loading-spinner` handling, OS-aware (`Ctrl`/`Cmd + A`) reactive-safe inputs, `StaleElementReferenceException` tolerance, and `ElementClickInterceptedException` JavaScript click fallback (zero `Thread.sleep()`).
- **Dark-Themed ExtentReports 5 Dashboard:** Configurable `DARK` / `STANDARD` theme, concise single-line `@Test(testName = ...)` titles, optional unique timestamped filenames (`ExtentReport_YYYY-MM-DD_HH-mm-ss.html`), and self-contained Base64 (`base64 img`) screenshots embedded on both **Pass** and **Fail** outcomes.
- **Multi-Sheet Excel TestReport:** `ExcelReportManager` (Apache POI) generates `Reports/TestReport/TestReport_YYYY-MM-DD_HH-mm-ss.xlsx` with two formatted sheets: **Summary** (Device/Browser totals, pass percentage, and colored Pie Chart) and **Test Cases** (green/red status cells, wrapped exception auto-height, timestamps, duration, and clickable `View Screenshot` links).
- **Pass & Failure Screenshots:** Automatically captured via `TestListener` (`ITestListener`) and saved as `.png` files in `Screenshots/` alongside Base64 embedding in the HTML report.
- **Human-Readable Step Logging:** `DriverEventListener` (`WebDriverListener`) logs clear UI actions (e.g., `Typed 'Admin' into Username field`, `Clicked 'Login' button`, icon-only button resolution like `Clicked 'Delete' button`, masked `********` passwords, JS fallback notices) to both Log4j2 (`log4j-slf4j-impl`) and ExtentReports.
- **Automatic Retry Analyzer:** `RetryAnalyzer` and `AnnotationTransformer` automatically retry transient failures and clean up retried attempts from the final Extent report.
- **Dynamic Test Data:** DataFaker generates randomized, collision-free employee names, 6-digit employee IDs, compliant system user credentials, and Buzz posts.
- **Data-Driven Testing:** Covers both TestNG `@DataProvider` and external UTF-8 CSV parsing via OpenCSV (`CsvUtils` with filesystem and classpath fallback).
- **Expanded Suite Coverage & Cleanup (26 Test Executions):** `smoke-suite.xml` and `regression-suite.xml` cover Login, Logout, Dashboard Widgets & Quick Launch, PIM Employee Search, Non-Existent Search & Reset, Add Employee + ID Search + Cleanup, Add Employee & Add User Required-Field Validation, Admin Duplicate Username Validation, Admin Module Access, System User Search & Create/Delete Lifecycle (with employee cleanup), Leave List & My Leave Navigation, Recruitment Candidate Create/Search/Delete Lifecycle, Candidate Validation, Status Filter & Reset, My Info Profile & Tabs, Directory Search & Reset, Buzz Post Create/Edit/Delete CRUD Lifecycle, `@DataProvider` Login, and CSV Data-Driven Login.
- **Centralized Configuration:** Managed in `src/test/resources/config.properties` with full CLI override support (`-D...`).
- **GitHub Actions CI/CD:** Automated headless Chrome runs via `.github/workflows/ci.yml` on pushes/PRs (plus manual dispatch for Smoke, Regression, or Full suites) with `Reports/`, `Screenshots/`, and logs uploaded as build artifacts.

---

## Project Structure

```text
orangehrm-selenium-testng/
├── .github/workflows/ci.yml               # GitHub Actions CI pipeline
├── pom.xml
├── src/
│   ├── main/java/com/orangehrm/
│   │   ├── pages/                         # Page Object Model classes (13 pages)
│   │   │   ├── BasePage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── DashboardPage.java
│   │   │   ├── AdminPage.java / AddUserPage.java
│   │   │   ├── PimPage.java / AddEmployeePage.java / EmployeeProfilePage.java
│   │   │   ├── LeavePage.java / RecruitmentPage.java
│   │   │   └── MyInfoPage.java / DirectoryPage.java / BuzzPage.java
│   │   └── utils/                         # Core framework utilities
│   │       ├── ConfigReader.java
│   │       ├── ExtentManager.java
│   │       └── ScreenshotUtils.java
│   └── test/
│       ├── java/com/orangehrm/
│       │   ├── listeners/                 # TestNG, WebDriver & Retry listeners
│       │   │   ├── TestListener.java
│       │   │   ├── DriverEventListener.java
│       │   │   ├── RetryAnalyzer.java
│       │   │   └── AnnotationTransformer.java
│       │   ├── tests/                     # BaseTest + 12 TestNG test classes (26 executions)
│       │   │   ├── BaseTest.java
│       │   │   ├── LoginTest.java / LogoutTest.java / DashboardTest.java
│       │   │   ├── AdminModuleTest.java / SearchEmployeeTest.java / AddEmployeeTest.java
│       │   │   ├── LeaveModuleTest.java / RecruitmentTest.java / MyInfoTest.java
│       │   │   ├── DirectoryTest.java / BuzzPostTest.java
│       │   │   └── LoginDataDrivenTest.java / LoginCsvDataDrivenTest.java
│       │   └── utils/                     # Test reporting & data utilities
│       │       ├── ExcelReportManager.java
│       │       ├── CsvUtils.java
│       │       └── TestDataGenerator.java
│       └── resources/
│           ├── config.properties          # Environment, browser, wait & report config
│           ├── log4j2.xml                 # Log4j2 console & file appenders
│           ├── testng.xml                 # Default parallel suite (26 executions)
│           ├── smoke-suite.xml            # Smoke test suite
│           ├── regression-suite.xml       # Regression test suite
│           └── testdata/loginData.csv     # External CSV credentials dataset
```

---

## Quick Start Runbook

```bash
# Clone the repository
git clone https://github.com/Madhan369/orangehrm-selenium-testng.git
cd orangehrm-selenium-testng

# 1. Run all tests (Default Suite - 26 executions, parallel classes)
mvn clean test

# 2. Run Smoke Suite
mvn test -DsuiteXmlFile=src/test/resources/smoke-suite.xml

# 3. Run Full Regression Suite
mvn test -DsuiteXmlFile=src/test/resources/regression-suite.xml

# 4. Filter by TestNG Groups
mvn test -Dgroups=smoke
mvn test -Dgroups=regression

# 5. Run Single Test Class
mvn test -Dtest=LoginTest
mvn test -Dtest=SearchEmployeeTest

# 6. Override Configuration from CLI
mvn test -Dheadless=false -Dbrowser=chrome
mvn test -Dbrowser=edge
mvn test -Dretry.count=0
mvn test -Dextent.report.theme=STANDARD -Dextent.report.timestamp=false
mvn test -Dexcel.report.timestamp=false -Dscreenshot.on.pass=false
```

---

## Configuration Reference (`src/test/resources/config.properties`)

| Key | Default | Description |
|---|---|---|
| `baseUrl` | `https://opensource-demo.orangehrmlive.com/...` | Target OrangeHRM login URL |
| `username` / `password` | `Admin` / `admin123` | Default login credentials |
| `browser` | `edge` | Target browser (`chrome`, `firefox`, `edge`) |
| `headless` | `true` | Run browser in headless mode (`1920x1080` viewport) |
| `explicitWait` | `15` | Explicit `WebDriverWait` timeout (seconds) |
| `pageLoadTimeout` | `45` | Page load navigation timeout (seconds) |
| `login.csv.path` | `src/test/resources/testdata/loginData.csv` | Path to external CSV login test dataset |
| `extent.report.dir` | `Reports/ExtentReport` | Output directory for ExtentReports HTML files |
| `extent.report.name` | `ExtentReport.html` | Base report filename |
| `extent.report.theme` | `DARK` | ExtentSpark theme (`DARK` or `STANDARD`) |
| `extent.report.timestamp` | `true` | Append run timestamp to report filename |
| `extent.report.timestamp.format` | `yyyy-MM-dd_HH-mm-ss` | `DateTimeFormatter` pattern for report timestamp |
| `screenshot.dir` | `Screenshots` | Directory for saved `.png` screenshots |
| `screenshot.on.pass` | `true` | Capture & attach screenshot on passing tests |
| `excel.report.enabled` | `true` | Enable multi-sheet Excel TestReport generation |
| `excel.report.dir` | `Reports/TestReport` | Output directory for Excel TestReport files |
| `excel.report.name` | `TestReport.xlsx` | Base Excel TestReport filename |
| `excel.report.timestamp` | `true` | Append run timestamp to Excel TestReport filename |
| `excel.report.timestamp.format` | `yyyy-MM-dd_HH-mm-ss` | `DateTimeFormatter` pattern for Excel TestReport timestamp |
| `log.dir` | `target/logs` | Output directory for Log4j2 execution logs |
| `log.file.name` | `automation.log` | Execution log filename |
| `retry.count` | `1` | Max automatic retries for failed tests |
| `use.dynamic.testdata` | `true` | Use DataFaker (`true`) or static fallback values (`false`) |

---

## Output Artifacts
- **ExtentReports Dashboard:** `Reports/ExtentReport/ExtentReport_YYYY-MM-DD_HH-mm-ss.html` (or `ExtentReport.html` when `extent.report.timestamp=false`)
- **Excel TestReport (Summary + Test Cases):** `Reports/TestReport/TestReport_YYYY-MM-DD_HH-mm-ss.xlsx` (or `TestReport.xlsx` when `excel.report.timestamp=false`)
- **Execution Log File:** `target/logs/automation.log`
- **Screenshots:** `Screenshots/*.png`
