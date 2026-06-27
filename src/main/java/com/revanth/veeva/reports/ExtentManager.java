package com.revanth.veeva.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {

    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("test-output/ExtentReport.html");
            spark.config().setDocumentTitle("NBA Automation Report");
            spark.config().setReportName("NBA Test Execution Results");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Tester", "Revanth");
            extent.setSystemInfo("Framework", "Selenium + Cucumber + TestNG");
            extent.setSystemInfo("Environment", "QA");
        }
        return extent;
    }
}
