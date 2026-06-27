package com.revanth.veeva.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import com.revanth.veeva.config.ConfigReader;
import com.revanth.veeva.utils.Log;
import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void initializeDriver() {
        String browser = ConfigReader.getProperty("browser");
        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                // If Chrome is running with --remote-debugging-port=9222, attach to it.
                // That real Chrome session has genuine fingerprints/cookies that bypass
                // Akamai bot-detection on shop.warriors.com. Falls back to fresh Chrome.
                String debugPort = ConfigReader.getProperty("chrome.debug.port", "");
                if (!debugPort.isEmpty()) {
                    chromeOptions.setExperimentalOption("debuggerAddress", "127.0.0.1:" + debugPort);
                    driver = new ChromeDriver(chromeOptions);
                    Log.logger.info("Attached to existing Chrome on port {}", debugPort);
                } else {
                    chromeOptions.addArguments("--start-maximized");
                    // Suppress Selenium automation signals — required for sites with bot-detection
                    chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                    chromeOptions.addArguments("--user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) " +
                            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/149.0.0.0 Safari/537.36");
                    chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
                    chromeOptions.setExperimentalOption("useAutomationExtension", false);
                    driver = new ChromeDriver(chromeOptions);
                    try {
                        ((org.openqa.selenium.chromium.ChromiumDriver) driver)
                                .executeCdpCommand("Page.addScriptToEvaluateOnNewDocument",
                                        java.util.Map.of("source",
                                                "Object.defineProperty(navigator,'webdriver',{get:()=>undefined});" +
                                                "window.chrome={runtime:{}};" +
                                                "Object.defineProperty(navigator,'plugins',{get:()=>[1,2,3]});" +
                                                "Object.defineProperty(navigator,'languages',{get:()=>['en-US','en']});"));
                    } catch (Exception cdpEx) {
                        Log.logger.warn("CDP script injection skipped: {}", cdpEx.getMessage());
                    }
                }
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                driver = new FirefoxDriver(firefoxOptions);
                driver.manage().window().maximize();
                break;
            default:
                throw new RuntimeException("Unsupported browser: " + browser);
        }

        driverThreadLocal.set(driver);
        Log.logger.info("Browser initialized: {}", browser);
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            String debugPort = ConfigReader.getProperty("chrome.debug.port", "");
            if (!debugPort.isEmpty()) {
                // Attached mode: don't quit the real browser, just release the reference
                Log.logger.info("Detached from existing Chrome — browser left open");
            } else {
                driver.quit();
                Log.logger.info("Browser closed");
            }
            driverThreadLocal.remove();
        }
    }
}

