package com.revanth.veeva.stepdefinitions;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.config.ConfigReader;
import com.revanth.veeva.pages.HomePage;
import com.revanth.veeva.utils.Log;
import io.cucumber.java.en.Given;
import org.openqa.selenium.WebDriver;

public class NavigationSteps {

    // ThreadLocal so parallel test threads each hold their own HomePage instance
    private static final ThreadLocal<HomePage> homePageHolder = new ThreadLocal<>();

    public static HomePage getHomePage() {
        return homePageHolder.get();
    }

    @Given("I navigate to the Warriors home page")
    public void navigateToWarriorsHomePage() {
        WebDriver driver = DriverFactory.getDriver();
        driver.get(ConfigReader.getProperty("cp.url"));
        HomePage homePage = new HomePage(driver);
        homePageHolder.set(homePage);
        homePage.closePopupIfPresent();
        Log.logger.info("Navigated to Warriors home page");
    }

    @Given("I navigate to the Sixers home page")
    public void navigateToSixersHomePage() {
        WebDriver driver = DriverFactory.getDriver();
        driver.get(ConfigReader.getProperty("dp1.url"));
        new BasePage(driver).closePopupIfPresent();
        Log.logger.info("Navigated to Sixers home page");
    }

    @Given("I navigate to the Bulls home page")
    public void navigateToBullsHomePage() {
        WebDriver driver = DriverFactory.getDriver();
        driver.get(ConfigReader.getProperty("dp2.url"));
        new BasePage(driver).closePopupIfPresent();
        Log.logger.info("Navigated to Bulls home page");
    }
}
