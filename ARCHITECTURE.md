# Framework Architecture — NBA Automation Suite

## Technology Stack

| Layer | Tool / Library | Version |
|---|---|---|
| Language | Java | 17 |
| Browser Automation | Selenium WebDriver | 4.33.0 |
| Driver Management | WebDriverManager | 5.9.2 |
| BDD Framework | Cucumber | 7.18.1 |
| Test Runner | TestNG | 7.10.2 |
| Build Tool | Maven + Surefire | 3.2.5 |
| Reporting | ExtentReports | 5.1.2 |
| JSON Parsing | Gson | 2.10.1 |
| Logging | Log4j2 | 2.24.3 |

---

## Project Structure

```
veeva-automation/
├── pom.xml                              # Maven dependencies & Surefire config
├── testng.xml                           # Full parallel suite (all 4 TCs)
├── testng-tc1.xml                       # Run TC1 in isolation
├── testng-tc2.xml                       # Run TC2 in isolation
├── testng-tc3.xml                       # Run TC3 in isolation
├── testng-tc4.xml                       # Run TC4 in isolation
│
├── src/
│   ├── main/java/com/revanth/veeva/
│   │   ├── base/
│   │   │   ├── DriverFactory.java       # ThreadLocal WebDriver, anti-bot Chrome options, CDP injection
│   │   │   └── BasePage.java            # PageFactory init, waits, JS utilities, popup handling
│   │   ├── config/
│   │   │   └── ConfigReader.java        # Reads config.properties (browser, URLs, wait timeouts)
│   │   ├── pages/
│   │   │   ├── HomePage.java            # Warriors home — nav, shop link, popup dismiss
│   │   │   ├── JacketsPage.java         # Warriors shop jackets — pagination, tile extraction
│   │   │   ├── NewsPage.java            # Warriors news — video feed count, age filtering
│   │   │   ├── SixersHomePage.java      # Sixers home — ticket carousel slides
│   │   │   └── BullsHomePage.java       # Bulls home — footer scroll, hyperlink extraction
│   │   ├── reports/
│   │   │   └── ExtentManager.java       # Singleton ExtentReports instance
│   │   └── utils/
│   │       ├── FileWriterUtil.java      # Write/append text files (TC1 output)
│   │       ├── Log.java                 # Log4j2 logger wrapper
│   │       ├── ScreenshotUtil.java      # Base64 screenshot capture for reports
│   │       └── TestDataReader.java      # Gson-based JSON testdata loader
│   │
│   └── test/java/com/revanth/veeva/
│       ├── hooks/
│       │   └── Hooks.java               # @Before/@After — driver init/quit, ExtentTest lifecycle, screenshot on fail
│       ├── runners/
│       │   └── TestRunner.java          # AbstractTestNGCucumberTests — tags injected from testng.xml
│       ├── stepdefinitions/
│       │   ├── NavigationSteps.java     # Given: navigate to Warriors/Sixers/Bulls home
│       │   ├── JacketsSteps.java        # TC1 — shop navigation, jacket extraction
│       │   ├── NewsSteps.java           # TC2 — video feed counting and age check
│       │   ├── SixersSteps.java         # TC3 — carousel slide validation
│       │   └── BullsSteps.java          # TC4 — footer link extraction and CSV write
│       └── diagnostics/
│           └── InspectShopPage.java     # Dev-only diagnostic; not part of test suite
│
└── src/test/resources/
    ├── features/
    │   ├── tc1_warriors_jackets.feature
    │   ├── tc2_warriors_news.feature
    │   ├── tc3_sixers_tickets.feature
    │   └── tc4_bulls_footer.feature
    ├── config/
    │   └── config.properties            # browser, URLs, wait seconds
    ├── testdata/
    │   └── testdata.json                # Expected slide titles/durations for TC3
    └── log4j2.xml                       # Log4j2 console + file appenders
```

---

## Component Relationships

```mermaid
graph TD
    subgraph TestNG_Execution
        XML[testng.xml / testng-tcN.xml]
        TR[TestRunner\nAbstractTestNGCucumberTests]
        XML -->|cucumber.filter.tags parameter| TR
    end

    subgraph Cucumber_Layer
        TR -->|discovers| FEAT[.feature files]
        TR -->|glue| STEPS[Step Definitions]
        TR -->|glue| HOOKS[Hooks.java]
    end

    subgraph Support
        HOOKS -->|init/quit| DF[DriverFactory]
        HOOKS -->|start/flush| EM[ExtentManager]
        STEPS -->|extends| BP[BasePage]
        BP -->|uses| DF
        STEPS -->|reads| CR[ConfigReader]
        STEPS -->|reads| TDR[TestDataReader]
        STEPS -->|writes| FWU[FileWriterUtil]
        STEPS -->|logs| LOG[Log / Log4j2]
    end

    subgraph Output
        EM -->|HTML report| EXTENT[test-output/ExtentReport.html]
        FWU -->|TC1 jacket list| TXT[test-output/jackets.txt]
        STEPS -->|TC4 CSV| CSV[test-output/bulls_footer_links.csv]
        TR -->|Cucumber HTML| CHTML[test-output/cucumber-report/index.html]
        TR -->|Cucumber JSON| CJSON[test-output/cucumber.json]
    end
```

---

## Test Execution Flow

```mermaid
sequenceDiagram
    participant M as Maven Surefire
    participant TNG as TestNG
    participant TR as TestRunner
    participant H as Hooks (@Before)
    participant SD as Step Definition
    participant PO as Page Object
    participant DF as DriverFactory
    participant BR as Browser (Chrome)

    M->>TNG: Load testng.xml, inject cucumber.filter.tags
    TNG->>TR: Start <test> block (e.g. @TC2)
    TR->>H: @Before scenario
    H->>DF: initializeDriver()
    DF->>BR: Launch Chrome with anti-bot options + CDP injection
    DF-->>H: WebDriver stored in ThreadLocal
    H->>H: Create ExtentTest node
    TR->>SD: Execute Gherkin steps
    SD->>PO: Call page object methods
    PO->>BR: Selenium actions (click, wait, JS execute)
    BR-->>PO: Elements / data
    PO-->>SD: Return results
    SD->>SD: Assert / write files / log
    TR->>H: @After scenario
    H->>DF: quitDriver()
    DF->>BR: driver.quit()
    H->>H: Flush ExtentReports (screenshot on failure)
```

---

## Tag Filtering Mechanism

```mermaid
graph LR
    A["testng.xml\n&lt;parameter name='cucumber.filter.tags'\nvalue='@TC2'/&gt;"] -->|ITestContext| B["AbstractTestNGCucumberTests\n.setUpClass()"]
    B -->|CucumberPropertiesProvider| C["Cucumber runtime\nfilters scenarios"]
    C -->|Matches @TC2| D["tc2_warriors_news.feature"]
    C -->|Skips| E["tc1, tc3, tc4 .feature files"]
```

Tags are **never hardcoded** in `TestRunner.java`. Each `<test>` block in `testng.xml` injects its own tag, so the same runner class executes a different scenario per XML block — enabling true parallel isolation.

---

## Parallel Execution Model

```mermaid
graph TD
    SUITE["testng.xml\nsuite parallel='tests' thread-count='4'"]
    SUITE --> T1["Thread 1\nTC1 @Warriors @Shop"]
    SUITE --> T2["Thread 2\nTC2 @Warriors @News"]
    SUITE --> T3["Thread 3\nTC3 @Sixers @Tickets"]
    SUITE --> T4["Thread 4\nTC4 @Bulls @Footer"]

    T1 --> D1["ThreadLocal WebDriver #1"]
    T2 --> D2["ThreadLocal WebDriver #2"]
    T3 --> D3["ThreadLocal WebDriver #3"]
    T4 --> D4["ThreadLocal WebDriver #4"]

    T1 --> E1["ThreadLocal ExtentTest #1"]
    T2 --> E2["ThreadLocal ExtentTest #2"]
    T3 --> E3["ThreadLocal ExtentTest #3"]
    T4 --> E4["ThreadLocal ExtentTest #4"]
```

`ThreadLocal` on both `WebDriver` (in `DriverFactory`) and `ExtentTest` (in `Hooks`) ensures zero cross-thread contamination during parallel runs.

---

## Design Patterns Applied

| Pattern | Where Used | Purpose |
|---|---|---|
| Page Object Model (POM) | `pages/` package | Encapsulate UI interactions; separate locators from test logic |
| Page Factory | `BasePage` constructor | `@FindBy` annotation-based lazy element initialisation |
| Factory (Driver) | `DriverFactory` | Centralise browser lifecycle; swap browser via config |
| Singleton | `ExtentManager` | One report instance shared across all threads |
| ThreadLocal | `DriverFactory`, `Hooks` | Isolate driver & report nodes per parallel thread |
| Facade | `BasePage` JS helpers | Hide raw JS/CDP complexity behind readable utility methods |
| Data-Driven | `TestDataReader` + `testdata.json` | Externalise TC3 expected values; zero hardcoding in steps |

---

## Anti-Bot Strategy (TC1)

```
Chrome launch options applied:
  --disable-blink-features=AutomationControlled
  excludeSwitches: ["enable-automation"]
  useAutomationExtension: false
  Custom User-Agent (real macOS Chrome string)

CDP: Page.addScriptToEvaluateOnNewDocument
  navigator.webdriver  → undefined
  window.chrome        → {runtime:{}}
  navigator.plugins    → [1, 2, 3]
  navigator.languages  → ['en-US','en']

Result: shop.warriors.com (Akamai Bot Management) still blocks
→ Hard "Access Denied" — no interactive challenge rendered to WebDriver.
TC1 is a known external dependency limitation (see ARTIFACTS.md).
```
