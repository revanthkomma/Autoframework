package com.revanth.veeva.stepdefinitions;

import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.hooks.Hooks;
import com.revanth.veeva.pages.NewsPage;
import com.revanth.veeva.utils.Log;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class NewsSteps {

    private NewsPage newsPage;
    private int totalVideoCount;
    private int videosOlderThan3Days;

    @When("I hover on the news menu item")
    public void hoverOnNewsMenuItem() {
        NavigationSteps.getHomePage().hoverOnNewsMenuItem();
    }

    @And("I click on New and Features")
    public void clickNewAndFeatures() {
        NavigationSteps.getHomePage().clickNewAndFeatures();
        newsPage = new NewsPage(DriverFactory.getDriver());
    }

    @Then("I count the total number of video feeds")
    public void countTotalVideoFeeds() {
        totalVideoCount = newsPage.getTotalVideoFeedCount();
        Hooks.getTest().info("Total video feeds on page: <b>" + totalVideoCount + "</b>");
        Log.logger.info("Total video feeds: {}", totalVideoCount);
        Assert.assertTrue(totalVideoCount > 0, "No video feeds found on the News & Features page");
    }

    @And("I count and log video feeds that are at least 3 days old")
    public void countVideoFeedsOlderThan3Days() {
        videosOlderThan3Days = newsPage.countVideoFeedsOlderThanDays(3);
        String message = "Video feeds >= 3 days old: <b>" + videosOlderThan3Days
                + "</b> out of total <b>" + totalVideoCount + "</b>";
        Hooks.getTest().info(message);
        Log.logger.info("Videos >= 3d old: {} / {}", videosOlderThan3Days, totalVideoCount);
    }
}
