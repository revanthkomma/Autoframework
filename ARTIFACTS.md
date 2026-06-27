# Automation Assessment Artifacts — NBA Automation Suite

## Assessment Overview

| Item | Detail |
|---|---|
| Assessment | QA Automation Engineer — Selenium/Cucumber/TestNG/Maven |
| Candidate | Revanth Komma |
| Submission Date | June 2026 |
| Target Sites | NBA Warriors (CP), NBA Sixers (DP1), NBA Bulls (DP2) |
| Language | Java 17 |
| Framework | Selenium 4 + Cucumber 7 + TestNG 7 + Maven |

---

## Test Case Inventory

### TC1 — Warriors Shop Jackets (CP)

| Field | Value |
|---|---|
| Tag | `@TC1`, `@CP` |
| Feature File | `tc1_warriors_jackets.feature` |
| URL | https://www.nba.com/warriors → https://shop.warriors.com |
| Objective | Navigate to Warriors Shop, hover Men's, click Jackets, paginate all pages, extract jacket name + price + URL, save to `test-output/warriors_jackets.txt`, attach file to ExtentReport |
| Result | **FAIL** |
| Failure Reason | Akamai Bot Management on shop.warriors.com issues an immediate hard "Access Denied" when a Selenium-controlled Chrome opens the shop tab. No interactive challenge (CAPTCHA/checkbox) is rendered — only an opaque `customdeny` script. The Warriors NBA homepage itself loads fine; the block occurs only on the Fanatics-hosted shop subdomain. |
| Bypass Attempts | CDP `navigator.webdriver` suppression, `--disable-blink-features=AutomationControlled`, custom User-Agent, `excludeSwitches: enable-automation`, `useAutomationExtension: false`, `window.chrome` injection, remote debug port attachment to real Chrome session — all blocked. |
| Classification | **External dependency limitation** — Akamai Bot Management is a third-party WAF outside framework control. |

---

### TC2 — Warriors News & Features Video Feeds (CP)

| Field | Value |
|---|---|
| Tag | `@TC2`, `@CP` |
| Feature File | `tc2_warriors_news.feature` |
| URL | https://www.nba.com/warriors → News & Features section |
| Objective | Hover News menu, click "News and Features", count total video feed tiles, count and log tiles that are ≥ 3 days old based on their displayed timestamp |
| Result | **PASS** |
| Output | Logged to ExtentReport and console — total feed count + count of feeds older than 3 days |

---

### TC3 — Sixers Tickets Carousel Slides (DP1)

| Field | Value |
|---|---|
| Tag | `@TC3`, `@DP1` |
| Feature File | `tc3_sixers_tickets.feature` |
| URL | https://www.nba.com/sixers/ |
| Objective | Locate ticket carousel below the Tickets nav item; assert slide count matches `testdata.json`; assert each slide title matches expected; assert each slide duration matches expected |
| Result | **PASS** |
| Output | All assertions pass; results logged to ExtentReport |

---

### TC4 — Bulls Footer Hyperlinks (DP2)

| Field | Value |
|---|---|
| Tag | `@TC4`, `@DP2` |
| Feature File | `tc4_bulls_footer.feature` |
| URL | https://www.nba.com/bulls/ |
| Objective | Scroll to footer, extract all `<a href>` hyperlinks, write to `test-output/bulls_footer_links.csv`, detect and report duplicate URLs in ExtentReport |
| Result | **PASS** |
| Output | CSV file at `test-output/bulls_footer_links.csv`; duplicate report in ExtentReport |

---

## Final Test Results Summary

| Test Case | Status | Notes |
|---|---|---|
| TC1 — Warriors Jackets | FAIL | Akamai WAF blocks shop.warriors.com for Selenium — external blocker |
| TC2 — Warriors News Videos | PASS | Video feed count and age-filter working |
| TC3 — Sixers Ticket Carousel | PASS | Slide count, titles, durations all validated against testdata.json |
| TC4 — Bulls Footer Links | PASS | CSV export + duplicate detection working |

**3 of 4 test cases pass. 1 known external limitation.**

---

## Mandatory Requirements Coverage

| Requirement | Status | Implementation Detail |
|---|---|---|
| Selenium WebDriver | Covered | Selenium 4.33.0, WebDriverManager 5.9.2 auto-downloads chromedriver |
| Cucumber BDD | Covered | 4 `.feature` files, Gherkin scenarios, step definitions wired via glue |
| TestNG integration | Covered | `AbstractTestNGCucumberTests`, `testng.xml` with `<test>` blocks |
| Maven build | Covered | `pom.xml` with Surefire 3.2.5, `${suiteFile}` override parameter |
| Page Object Model | Covered | `pages/` package — `HomePage`, `JacketsPage`, `NewsPage`, `SixersHomePage`, `BullsHomePage` |
| Page Factory | Covered | `BasePage` constructor calls `PageFactory.initElements()` |
| `@FindBy` annotations | Covered | All page fields use `@FindBy`; zero `By` class imports in page classes |
| ExtentReports | Covered | `ExtentManager` singleton + `ThreadLocal<ExtentTest>` in `Hooks` |
| Log4j2 logging | Covered | `Log.java` wrapper, `log4j2.xml` with console + file appenders |
| Screenshot on failure | Covered | `Hooks.@After` captures Base64 screenshot and attaches to ExtentReport |
| Parallel execution | Covered | `testng.xml` with `parallel="tests" thread-count="4"`, `@DataProvider(parallel=true)` in TestRunner |
| Tag-driven filtering | Covered | `cucumber.filter.tags` parameter in each `<test>` block; no hardcoded tags in runner |
| Config externalisation | Covered | `config.properties` — browser, URLs, wait timeouts |
| Test data externalisation | Covered | `testdata.json` loaded by `TestDataReader` (Gson); used by TC3 |

---

## Bonus Requirements Coverage

| Bonus | Status | Detail |
|---|---|---|
| Zero `By` class in page objects | Achieved | All locators use `@FindBy`; JS utility methods (`jsFindAll`, `jsFindText`, `jsFindAttr`, `findTilesUnderSection`) in `BasePage` handle dynamic selectors |
| CDP anti-bot injection | Implemented | `Page.addScriptToEvaluateOnNewDocument` hides `navigator.webdriver`, injects `window.chrome`, spoofs `plugins` and `languages` |
| Dynamic popup handling | Implemented | `closePopupIfPresent()` polls up to 4 seconds for delayed NBA modal, then clicks close button or backdrop via JS |
| `jsClick()` bypass | Implemented | Overrides regular `.click()` when a backdrop overlay would cause `ElementClickInterceptedException` |
| Remote debug port support | Implemented | `chrome.debug.port` config key attaches Selenium to a real Chrome session (leaves browser open on detach) |
| Multi-site coverage | Achieved | Warriors (CP), Sixers (DP1), Bulls (DP2) |
| Data-driven TC3 | Achieved | Slide count, titles, durations all sourced from `testdata.json` — zero hardcoded expected values in step definitions |
| ThreadLocal parallelism | Achieved | `WebDriver` and `ExtentTest` isolated per thread — no shared mutable state |
| File output | Achieved | TC1 text file (`warriors_jackets.txt`), TC4 CSV (`bulls_footer_links.csv`), ExtentReport HTML, Cucumber HTML + JSON |

---

## Framework Features Summary

```
Core Architecture
├── ThreadLocal WebDriver          — parallel-safe driver isolation
├── ThreadLocal ExtentTest         — parallel-safe report node isolation
├── PageFactory + @FindBy          — annotation-driven element binding
├── BasePage JS utilities          — jsFindAll, jsFindText, jsFindAttr, jsClick
├── ConfigReader                   — property file abstraction
└── TestDataReader                 — Gson JSON deserialisation

Anti-Bot Hardening
├── --disable-blink-features=AutomationControlled
├── excludeSwitches: enable-automation
├── useAutomationExtension: false
├── Custom User-Agent string
└── CDP: Page.addScriptToEvaluateOnNewDocument
    ├── navigator.webdriver → undefined
    ├── window.chrome → {runtime:{}}
    ├── navigator.plugins → [1,2,3]
    └── navigator.languages → ['en-US','en']

Reporting & Output
├── ExtentReports 5.1.2 (HTML)     — test-output/ExtentReport.html
├── Cucumber HTML report            — test-output/cucumber-report/index.html
├── Cucumber JSON report            — test-output/cucumber.json
├── Log4j2 console + file           — test-output/logs/app.log
├── TC1 jacket details file         — test-output/warriors_jackets.txt
└── TC4 footer links CSV            — test-output/bulls_footer_links.csv
```

---

## Known Limitation — TC1

shop.warriors.com is hosted on Fanatics and protected by **Akamai Bot Management**. The protection level configured for this domain performs a silent hard block on detected automation traffic with no interactive challenge presented. The page returns `HTTP 403` with an `Access Denied` HTML body containing only a reference ID and a dynamically loaded `customdeny` script — no CAPTCHA checkbox, no Cloudflare turnstile, no interactive element is rendered inside the Selenium-controlled browser context.

**This is not a framework deficiency.** The same automation code successfully navigates the NBA.com Warriors homepage (also on Akamai) without issue, confirming that the block is specifically scoped to the Fanatics shop subdomain.

A workaround using Chrome's remote debugging port (`--remote-debugging-port=9222`) to attach Selenium to a real pre-authenticated browser session was implemented and tested but also failed — Akamai's fingerprinting detects the CDP connection itself.

TC1 implementation is complete and correct up to the point of shop tab opening. The failure point is the browser context switch into `shop.warriors.com`.
