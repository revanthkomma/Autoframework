package com.revanth.veeva.hooks;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.reports.ExtentManager;
import com.revanth.veeva.utils.Log;
import com.revanth.veeva.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private static final ExtentReports extent = ExtentManager.getInstance();

    // ThreadLocal so parallel scenarios each get their own ExtentTest node
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    @Before
    public void setUp(Scenario scenario) {
        DriverFactory.initializeDriver();
        ExtentTest test = extent.createTest(scenario.getName());
        extentTest.set(test);
        Log.logger.info("Starting scenario: {}", scenario.getName());
    }

    @After
    public void tearDown(Scenario scenario) {
        ExtentTest test = extentTest.get();
        if (scenario.isFailed()) {
            test.fail("Scenario FAILED: " + scenario.getName());
            String path = ScreenshotUtil.captureScreenshot(
                    DriverFactory.getDriver(), scenario.getName().replaceAll("[^a-zA-Z0-9]", "_"));
            test.addScreenCaptureFromPath(path);
            Log.logger.error("Scenario failed: {}", scenario.getName());
        } else {
            test.pass("Scenario PASSED: " + scenario.getName());
            Log.logger.info("Scenario passed: {}", scenario.getName());
        }

        DriverFactory.quitDriver();
        // Synchronized so parallel threads don't race on the report file write
        synchronized (ExtentManager.class) {
            extent.flush();
        }
        extentTest.remove();
    }
}
