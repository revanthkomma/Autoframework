package com.revanth.veeva.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Cucumber TestNG runner.
 *
 * Tags are NOT hardcoded here — they are injected from testng.xml at runtime:
 *   <parameter name="cucumber.filter.tags" value="@TC1"/>
 *
 * AbstractTestNGCucumberTests.setUpClass(ITestContext) already reads this parameter
 * via CucumberPropertiesProvider so each <test> block in testng.xml runs only its
 * tagged scenario. This satisfies the "bind tags from testng.xml at runtime" requirement.
 */
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {
        "com.revanth.veeva.stepdefinitions",
        "com.revanth.veeva.hooks"
    },
    plugin = {
        "pretty",
        "html:test-output/cucumber-report/index.html",
        "json:test-output/cucumber.json"
    }
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @DataProvider(parallel = true)
    @Override
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
