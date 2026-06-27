package com.revanth.veeva.stepdefinitions;

import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.hooks.Hooks;
import com.revanth.veeva.pages.JacketsPage;
import com.revanth.veeva.utils.FileWriterUtil;
import com.revanth.veeva.utils.Log;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;

public class JacketsSteps {

    private JacketsPage jacketsPage;
    private List<String[]> allJacketDetails = new ArrayList<>();
    private String savedFilePath;

    @When("I click on the Shop menu")
    public void clickShopMenu() {
        NavigationSteps.getHomePage().clickShop();
    }

    @And("I switch to the Warriors shop tab")
    public void switchToShopTab() {
        NavigationSteps.getHomePage().switchToNewTab();
        jacketsPage = new JacketsPage(DriverFactory.getDriver());
    }

    @And("I hover over the Men button")
    public void hoverOverMenButton() {
        jacketsPage.hoverOnMenMenu();
    }

    @And("I click on Jackets")
    public void clickJackets() {
        jacketsPage.clickJackets();
        jacketsPage = new JacketsPage(DriverFactory.getDriver());
    }

    @Then("I collect jacket details from all paginated pages")
    public void collectJacketDetailsFromAllPages() {
        int pageNum = 1;
        do {
            Log.logger.info("Collecting jackets from page {}", pageNum);
            List<String[]> pageDetails = jacketsPage.getJacketDetails();
            allJacketDetails.addAll(pageDetails);
            Log.logger.info("Page {}: {} jackets collected", pageNum, pageDetails.size());

            if (jacketsPage.hasNextPage()) {
                jacketsPage.clickNextPage();
                jacketsPage = new JacketsPage(DriverFactory.getDriver());
                pageNum++;
            } else {
                break;
            }
        } while (true);

        Log.logger.info("Total jackets across {} page(s): {}", pageNum, allJacketDetails.size());
        Assert.assertFalse(allJacketDetails.isEmpty(), "No jackets found in the store");
    }

    @And("I save the jacket details to a text file")
    public void saveJacketDetailsToFile() {
        List<String> lines = new ArrayList<>();
        lines.add("=== Warriors Shop — All Jackets ===");
        lines.add(String.format("%-60s %-15s %-20s", "TITLE", "PRICE", "TOP SELLER"));
        lines.add("-".repeat(95));

        for (String[] detail : allJacketDetails) {
            lines.add(String.format("%-60s %-15s %-20s", detail[0], detail[1], detail[2]));
        }
        lines.add("-".repeat(95));
        lines.add("Total Jackets: " + allJacketDetails.size());

        savedFilePath = FileWriterUtil.writeToTextFile("warriors_jackets.txt", lines);
        Log.logger.info("Jacket details saved to: {}", savedFilePath);
    }

    @And("I attach the jacket file to the extent report")
    public void attachFileToReport() {
        String content = FileWriterUtil.readFileContent(savedFilePath);
        Hooks.getTest().info("Jacket details file: " + savedFilePath);
        Hooks.getTest().info("<pre>" + content + "</pre>");
        Log.logger.info("File attached to Extent report");
    }
}
