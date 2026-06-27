package com.revanth.veeva.stepdefinitions;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.hooks.Hooks;
import com.revanth.veeva.pages.SixersHomePage;
import com.revanth.veeva.utils.Log;
import com.revanth.veeva.utils.TestDataReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class SixersSteps {

    private SixersHomePage sixersHomePage;
    private List<String> actualSlideTitles;
    private List<Long> actualSlideDurations;
    private int actualSlideCount;

    @When("I locate the carousel slides below the Tickets menu")
    public void locateCarouselSlides() {
        sixersHomePage = new SixersHomePage(DriverFactory.getDriver());
        actualSlideCount = sixersHomePage.getSlideCount();
        actualSlideTitles = sixersHomePage.getSlideTitles();
        Hooks.getTest().info("Slides found: <b>" + actualSlideCount + "</b>");
    }

    @Then("the number of slides should match the expected count from test data")
    public void validateSlideCount() {
        int expected = TestDataReader.getInt("tc3", "expectedSlidesCount");
        Hooks.getTest().info("Expected slides: " + expected + " | Actual: " + actualSlideCount);
        Assert.assertEquals(actualSlideCount, expected,
                "Slide count mismatch. Expected: " + expected + ", Actual: " + actualSlideCount);
        Log.logger.info("Slide count validated: {}", actualSlideCount);
    }

    @And("each slide title should match the expected titles from test data")
    public void validateSlideTitles() {
        JsonArray slides = TestDataReader.getArray("tc3", "slides");
        SoftAssert softAssert = new SoftAssert();

        for (int i = 0; i < slides.size() && i < actualSlideTitles.size(); i++) {
            JsonObject slideData = slides.get(i).getAsJsonObject();
            String expected = slideData.get("title").getAsString();
            String actual = actualSlideTitles.get(i);

            Hooks.getTest().info("Slide " + (i + 1) + " — Expected: <b>" + expected
                    + "</b> | Actual: <b>" + actual + "</b>");

            softAssert.assertTrue(actual.contains(expected),
                    "Slide " + (i + 1) + " title mismatch. Expected: " + expected + ", Actual: " + actual);
            Log.logger.info("Slide {} title — Expected: {}, Actual: {}", i + 1, expected, actual);
        }
        softAssert.assertAll();
    }

    @And("each slide duration should match the expected duration from test data")
    public void validateSlideDurations() {
        actualSlideDurations = sixersHomePage.getSlideDurations();
        JsonArray slides = TestDataReader.getArray("tc3", "slides");
        SoftAssert softAssert = new SoftAssert();

        for (int i = 0; i < slides.size() && i < actualSlideDurations.size(); i++) {
            JsonObject slideData = slides.get(i).getAsJsonObject();
            long expectedSec = slideData.get("expectedDurationSeconds").getAsLong();
            long actualSec = actualSlideDurations.get(i);
            long tolerance = 8; // ±8s — carousel auto-advance timing varies per load

            Hooks.getTest().info("Slide " + (i + 1) + " duration — Expected: ~" + expectedSec
                    + "s | Actual: " + actualSec + "s");

            softAssert.assertTrue(Math.abs(actualSec - expectedSec) <= tolerance,
                    "Slide " + (i + 1) + " duration mismatch. Expected: ~" + expectedSec
                            + "s, Actual: " + actualSec + "s");
            Log.logger.info("Slide {} duration — Expected: {}s, Actual: {}s", i + 1, expectedSec, actualSec);
        }
        softAssert.assertAll();
    }
}
