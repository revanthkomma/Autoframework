# NBA Automation Suite — Setup & Execution Guide

Selenium 4 + Cucumber 7 + TestNG 7 + Maven automation framework covering NBA Warriors (CP), Sixers (DP1), and Bulls (DP2) websites.

---

## Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17 or later | https://adoptium.net/ |
| Apache Maven | 3.8+ | https://maven.apache.org/download.cgi |
| Google Chrome | Latest stable | https://www.google.com/chrome/ |
| Git (optional) | Any | https://git-scm.com/ |

> ChromeDriver is **automatically downloaded** by WebDriverManager — no manual installation needed.

---

## Verify Prerequisites

### macOS
```bash
java -version
# Expected: openjdk 17.x.x or later

mvn -version
# Expected: Apache Maven 3.8.x or later

google-chrome --version
# or
/Applications/Google\ Chrome.app/Contents/MacOS/Google\ Chrome --version
```

### Windows (Command Prompt or PowerShell)
```cmd
java -version
mvn -version
```
Ensure `JAVA_HOME` is set and both `%JAVA_HOME%\bin` and Maven's `bin` directory are on your `PATH`.

**Set JAVA_HOME on Windows (if not already set):**
```cmd
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-17.x.x.x-hotspot"
setx PATH "%PATH%;%JAVA_HOME%\bin"
```
Restart the terminal after setting environment variables.

---

## Installation

### 1. Clone or Extract the Project

```bash
# If cloning from Git:
git clone <repository-url>
cd veeva-automation

# If extracting from ZIP:
# Unzip to a folder, then navigate to it
cd veeva-automation
```

### 2. Install Dependencies

```bash
mvn clean install -DskipTests
```

This downloads all Maven dependencies into your local `.m2` repository. Internet access is required for first-time setup.

---

## Project Structure (Quick Reference)

```
veeva-automation/
├── pom.xml                          # Build configuration
├── testng.xml                       # Full suite — runs all 4 TCs in parallel
├── src/
│   ├── main/java/                   # Framework (pages, base, utils, config)
│   └── test/
│       ├── java/                    # Hooks, runner, step definitions
│       └── resources/
│           ├── features/            # .feature files (TC1–TC4)
│           ├── config/
│           │   └── config.properties
│           └── testdata/
│               └── testdata.json    # Expected data for TC3
└── test-output/                     # Generated after run (reports, CSV, logs)
```

---

## Configuration

Edit `src/test/resources/config/config.properties` if you need to change settings:

```properties
browser=chrome
cp.url=https://www.nba.com/warriors
dp1.url=https://www.nba.com/sixers/
dp2.url=https://www.nba.com/bulls/
explicit.wait.seconds=30
implicit.wait.seconds=10
```

> Do **not** add `chrome.debug.port` unless you are explicitly using the remote debug port workaround described at the end of this guide.

---

## Running Tests

### Run All 4 Test Cases in Parallel

```bash
mvn clean test
```

This uses `testng.xml` by default (configured in `pom.xml`). All 4 tests run in parallel with 4 threads.

---

### Run Individual Test Cases

Use the Cucumber tag filter to run a single TC:

**macOS / Linux:**
```bash
mvn clean test -Dcucumber.filter.tags="@TC1"
mvn clean test -Dcucumber.filter.tags="@TC2"
mvn clean test -Dcucumber.filter.tags="@TC3"
mvn clean test -Dcucumber.filter.tags="@TC4"
```

**Windows (Command Prompt):**
```cmd
mvn clean test -Dcucumber.filter.tags="@TC2"
```

**Windows (PowerShell):**
```powershell
mvn clean test "-Dcucumber.filter.tags=@TC2"
```

---

## Expected Test Results

| Test Case | Expected Result | Notes |
|---|---|---|
| TC1 — Warriors Jackets | FAIL | Akamai Bot Management on shop.warriors.com blocks WebDriver — known external limitation |
| TC2 — Warriors News Videos | PASS | Counts video feeds and feeds older than 3 days |
| TC3 — Sixers Ticket Slides | PASS | Validates carousel slide count, titles, and durations against testdata.json |
| TC4 — Bulls Footer Links | PASS | Extracts footer links to CSV, reports duplicates |

---

## Test Output Files

All output is written to the `test-output/` directory (created automatically on first run):

| File | Description |
|---|---|
| `test-output/ExtentReport.html` | Detailed HTML report — open in any browser |
| `test-output/cucumber-report/index.html` | Cucumber HTML report |
| `test-output/cucumber.json` | Cucumber JSON report (CI integration) |
| `test-output/warriors_jackets.txt` | TC1 — jacket names, prices, URLs (if shop loaded) |
| `test-output/bulls_footer_links.csv` | TC4 — all footer hyperlinks with duplicate flag |
| `test-output/logs/app.log` | Log4j2 application log |

### View the ExtentReport

**macOS:**
```bash
open test-output/ExtentReport.html
```

**Windows:**
```cmd
start test-output\ExtentReport.html
```

---

## Troubleshooting

### ChromeDriver version mismatch
WebDriverManager auto-resolves the correct driver version. If you see a version mismatch error, ensure you have internet access and run:
```bash
mvn clean test -DsuiteFile=testng-tc2.xml
```
WebDriverManager will re-download the matching driver on the next run.

### `JAVA_HOME` not set (Windows)
If Maven reports `JAVA_HOME not found`, set it as described in the Prerequisites section and restart your terminal.

### Popup blocks test execution
The framework automatically dismisses the NBA email-capture modal using a 4-second dynamic wait + JavaScript click. If a new type of popup appears, check `BasePage.closePopupIfPresent()`.

### Tests run but screenshots show blank
Ensure `test-output/` directory exists and is writable. The directory is created automatically by `ScreenshotUtil`, but some OS configurations may require manual creation:
```bash
mkdir -p test-output
```

### Only one test runs instead of all 4
Ensure you are running `mvn clean test` (which uses `testng.xml`) and not a specific `testng-tcN.xml`.

---

## Running on Windows — Additional Notes

1. Use **Command Prompt** or **PowerShell** (not Git Bash for Maven commands, as path separators can differ).
2. Wrap Maven `-D` parameters in double quotes in PowerShell: `"-DsuiteFile=testng-tc2.xml"`
3. Chrome must be installed at its default location. WebDriverManager detects it automatically.
4. The `test-output/` directory uses forward slashes in code — this works on both Windows and macOS.

---

## Remote Debug Port Workaround (TC1 — Advanced)

> This is an advanced workaround for the Akamai bot block on shop.warriors.com. It may not be reliable across environments.

If you want to attempt TC1 with a real Chrome session:

**Step 1 — Launch Chrome with debug port:**

macOS:
```bash
open -a "Google Chrome" --args --remote-debugging-port=9222
```

Windows:
```cmd
"C:\Program Files\Google\Chrome\Application\chrome.exe" --remote-debugging-port=9222
```

**Step 2 — Manually navigate to shop.warriors.com in that Chrome window** and wait until the shop loads.

**Step 3 — Add to `config.properties`:**
```properties
chrome.debug.port=9222
```

**Step 4 — Run TC1:**
```bash
mvn clean test -DsuiteFile=testng-tc1.xml
```

**Step 5 — After testing, remove the debug port line from `config.properties`** to restore normal behaviour for TC2/TC3/TC4.

> Note: Selenium will attach to the existing Chrome session and not close it when done.

---

## Test Data

TC3 (Sixers carousel) reads expected values from `src/test/resources/testdata/testdata.json`. If the Sixers website updates its ticket carousel content, update this file to match:

```json
{
  "sixers": {
    "ticketSlides": {
      "expectedCount": 3,
      "slides": [
        { "title": "Season Tickets", "duration": "Starting at $XX" },
        ...
      ]
    }
  }
}
```

---

## Framework Summary

- **Pattern:** Page Object Model with Page Factory (`@FindBy` on all elements)
- **Parallelism:** `ThreadLocal<WebDriver>` per thread, `ThreadLocal<ExtentTest>` per thread
- **Tag routing:** `cucumber.filter.tags` injected from `testng.xml` — no hardcoded tags in runner
- **No `By` class:** All dynamic lookups use JS utilities in `BasePage` (`jsFindAll`, `jsFindText`, `jsFindAttr`)
- **Anti-bot:** CDP `navigator.webdriver` suppression + Chrome flags on every browser launch
- **Reporting:** ExtentReports (HTML), Cucumber HTML/JSON, Log4j2 file logging, screenshot on failure
