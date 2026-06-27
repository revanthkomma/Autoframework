package com.revanth.veeva.stepdefinitions;

import com.revanth.veeva.base.DriverFactory;
import com.revanth.veeva.hooks.Hooks;
import com.revanth.veeva.pages.BullsHomePage;
import com.revanth.veeva.utils.FileWriterUtil;
import com.revanth.veeva.utils.Log;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BullsSteps {

    private BullsHomePage bullsHomePage;
    private List<String[]> footerLinkDetails;
    private String csvFilePath;

    @When("I scroll to the footer section")
    public void scrollToFooter() {
        bullsHomePage = new BullsHomePage(DriverFactory.getDriver());
        bullsHomePage.scrollToFooter();
    }

    @Then("I extract all footer hyperlinks into a CSV file")
    public void extractFooterLinksToCSV() {
        footerLinkDetails = bullsHomePage.getFooterLinkDetails();
        Assert.assertFalse(footerLinkDetails.isEmpty(), "No footer links found");

        // Build CSV rows: header + data
        List<String[]> csvRows = new ArrayList<>();
        csvRows.add(new String[]{"Category", "Link Text", "URL"});
        csvRows.addAll(footerLinkDetails);

        csvFilePath = FileWriterUtil.writeToCsvFile("bulls_footer_links.csv", csvRows);
        Hooks.getTest().info("Footer links CSV saved: <b>" + csvFilePath + "</b>");
        Hooks.getTest().info("Total footer links extracted: <b>" + footerLinkDetails.size() + "</b>");
        Log.logger.info("Footer links written to CSV: {}", csvFilePath);
    }

    @And("I report any duplicate hyperlinks found in the footer")
    public void reportDuplicateHyperlinks() {
        Map<String, Integer> urlCount = new HashMap<>();
        for (String[] row : footerLinkDetails) {
            String url = row[2];
            urlCount.put(url, urlCount.getOrDefault(url, 0) + 1);
        }

        List<String> duplicates = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : urlCount.entrySet()) {
            if (entry.getValue() > 1) {
                duplicates.add(entry.getKey() + " (appears " + entry.getValue() + " times)");
            }
        }

        if (duplicates.isEmpty()) {
            Hooks.getTest().pass("No duplicate hyperlinks found in the Bulls footer.");
            Log.logger.info("No duplicates found in Bulls footer");
        } else {
            StringBuilder sb = new StringBuilder("<b>Duplicate hyperlinks found:</b><ul>");
            for (String dup : duplicates) {
                sb.append("<li>").append(dup).append("</li>");
                Log.logger.warn("Duplicate footer link: {}", dup);
            }
            sb.append("</ul>");
            Hooks.getTest().warning(sb.toString());
            Log.logger.warn("{} duplicate hyperlinks found in Bulls footer", duplicates.size());
        }

        // Report as info rather than failing — the task asks to "report if any duplicate"
        Hooks.getTest().info("Duplicate check complete. Duplicates found: <b>" + duplicates.size() + "</b>");
    }
}
