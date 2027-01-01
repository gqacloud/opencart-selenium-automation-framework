# OpenCart Selenium Automation Framework

[![CI](https://github.com/gqacloud/opencart-selenium-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/gqacloud/opencart-selenium-automation-framework/actions/workflows/ci.yml)

A scalable and maintainable **Hybrid Selenium Automation Framework** built using **Java, Selenium WebDriver, TestNG, and Maven**.

The framework follows **Page Object Model (POM)** principles, supports **data-driven testing using JSON and Excel**, enables **cross-browser execution**, and uses **thread-safe WebDriver management** for parallel execution.

It includes **centralized configuration**, **reusable utility classes**, **structured logging with Log4j2**, and **rich Extent Reports**, making it suitable for **real-world enterprise automation projects** and **CI/CD pipelines**.

---

## 🚀 Features

- 🧬 Hybrid Selenium Automation Framework using Java  
- 🧱 Page Object Model (POM) for clean and maintainable test design  
- 🧪 TestNG-based execution with parallel run support  
- 📊 Data-driven testing using JSON and Excel  
- 🌐 Cross-browser execution support  
- ⚙️ Centralized configuration via `src/main/resources/config.properties`
- 📈 Extent Reports with logs and screenshots  
- 📦 Maven build & dependency management  
- 🤝 Maven-based test execution for CI integration
- 🐳 Dockerized Selenium Grid support  

---

## ⚙️ Tech Stack

| Tool / Library | Purpose |
|---------------|---------|
| Java 25 | Programming language and minimum build JDK |
| Selenium WebDriver | UI automation |
| TestNG | Test execution & management |
| Maven | Build & dependency management |
| Extent Reports | Reporting |
| Log4j2 | Logging |
| Apache POI | Excel handling |
| Gson | JSON handling |
| Docker | Distributed test execution |

---

## 🌐 Supported Browsers

- Google Chrome  
- Mozilla Firefox  
- Microsoft Edge  

> Execution environment settings are in `config.properties`; browser and operating system selection are in TestNG XML files.

---

## 📂 Test Data Management

- **JSON** – Structured test data  
- **Excel** – Data-driven testing  
- Centralized data readers for easy maintenance and scalability  

---

## 🚀 How to Run Tests

### ▶️ Available TestNG suites

- `master.xml` — full regression suite in Chrome; this is the suite used by `mvn clean test`.
- `ci-smoke.xml` — two credential-free login checks used by GitHub Actions.
- `crossbrowser.xml` — full regression suite in Chrome, Edge, and Firefox. The three browser runs are intentional.

To run one in Eclipse, right-click the suite XML and choose **Run As → TestNG Suite**.

---

### ▶️ Run via Maven

```bash
mvn clean test
```

### Test account credentials

Tests that sign in or verify an existing account use `OPENCART_TEST_EMAIL` and `OPENCART_TEST_PASSWORD` from the process environment. Tests that need an account are skipped when these variables are missing.

In PowerShell, set them for the current terminal before running Maven:

```powershell
$env:OPENCART_TEST_EMAIL = "your-test-account-email"
$env:OPENCART_TEST_PASSWORD = "your-test-account-password"
mvn clean test
```

In Eclipse, add the same variables to the test Run Configuration's **Environment** tab. For CI, store them as repository or organization secrets and pass them to the test job as environment variables.

---

## 🔄 CI/CD Integration

GitHub Actions runs the Java 25 smoke suite on pushes and pull requests targeting `main`, and can also be started manually from the Actions tab. The suite runs `rejectsInvalidCredentials` and `rejectsEmptyCredentials` in headless browser mode; it does not require test-account secrets. Surefire reports are uploaded as a workflow artifact, including when tests fail.

To run the same smoke suite locally:

```bash
mvn --batch-mode -Dheadless=true -Dsurefire.suiteXmlFiles=src/test/resources/testng/ci-smoke.xml test
```

The workflow status appears in the badge above and in the repository's Actions tab.

---

## 🐳 Docker Execution (Selenium Grid)

### Prerequisites
- Docker
- Docker Compose

### ▶️ Start Selenium Grid

```bash
docker-compose up -d
```

Verify Grid:
```
http://localhost:4444
```

### ▶️ Execute Tests on Grid

Update `src/main/resources/config.properties`:
```properties
exe_env=remote
grid_url=http://localhost:4444/wd/hub
```

Choose the browser and operating system through the selected TestNG suite XML.

Run:
```bash
mvn clean test
```

### ▶️ Stop Selenium Grid

```bash
docker-compose down
```

---

## 🧬 Project Structure

```text
opencart-selenium-automation-framework/
│
├── README.md
├── pom.xml
├── docker-compose.yaml
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.framework
│   │   │       ├── base          # BaseTest
│   │   │       ├── components    # Reusable UI components
│   │   │       ├── constants     # Timeout constants
│   │   │       ├── driver        # WebDriver factory & manager
│   │   │       ├── model         # POJOs for test data
│   │   │       ├── pages         # Page Object classes
│   │   │       └── utils
│   │   │           ├── data      # Data providers & readers
│   │   │           ├── helpers   # Common utilities
│   │   │           └── reports   # Extent report listener
│   │   │
│   │   └── resources
│   │       ├── config.properties
│   │       └── log4j2.xml
│   │
│   └── test
│       ├── java
│       │   └── com.framework.tests
│       │       ├── login
│       │       ├── registration
│       │       ├── search
│       │       ├── cart
│       │       └── purchase
│       │
│       └── resources
│           ├── testdata          # JSON / Excel test data
│           └── testng            # TestNG suite XMLs
│
├── reports                       # Extent report output
├── logs                          # Execution logs
├── scripts                       # Utility scripts
└── target                        # Maven build output
```

---

## 🧠 Design Philosophy

- Clear separation of **framework code** and **test logic**
- Feature-based test organization for scalability
- Reusable utilities and centralized configuration
- Designed for **parallel execution**, **CI/CD**, and **enterprise usage**

---

## ✅ Final Notes

- Follows industry best practices
- Suitable for real-world automation projects
- Easy to scale, maintain, and integrate into CI/CD pipelines
