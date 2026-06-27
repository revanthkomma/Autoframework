package com.revanth.veeva.pages;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class NewsPage extends BasePage {

    // Heading element for the VIDEOS section on the News & Features page
    @FindBy(xpath = "//h3[@data-testid='heading' and normalize-space(text())='VIDEOS']")
    private WebElement videosHeading;

    public NewsPage(WebDriver driver) {
        super(driver);
    }

    public int getTotalVideoFeedCount() {
        wait.until(ExpectedConditions.visibilityOf(videosHeading));
        List<WebElement> tiles = findTilesUnderSection("VIDEOS");
        int count = tiles.size();
        Log.logger.info("Total video feeds found: {}", count);
        return count;
    }

    /**
     * Counts video tiles whose age label represents >= daysThreshold days old.
     * Labels: "14h" -> 0 days, "1d" -> 1, "3d" -> 3, "2w" -> 14, "1m" -> 30.
     */
    public int countVideoFeedsOlderThanDays(int daysThreshold) {
        List<WebElement> tiles = findTilesUnderSection("VIDEOS");
        int count = 0;

        for (WebElement tile : tiles) {
            try {
                List<WebElement> spans = jsFindAll(tile, "span");
                for (WebElement span : spans) {
                    String text = span.getText().trim();
                    int ageDays = parseAgeLabelToDays(text);
                    if (ageDays >= daysThreshold) {
                        count++;
                        Log.logger.info("Video age '{}' = {}d >= {}d threshold", text, ageDays, daysThreshold);
                        break;
                    }
                }
            } catch (Exception e) {
                Log.logger.warn("Could not read age label: {}", e.getMessage());
            }
        }

        Log.logger.info("Video feeds >= {}d old: {}", daysThreshold, count);
        return count;
    }

    private int parseAgeLabelToDays(String label) {
        if (label == null || label.isBlank()) return -1;
        label = label.trim().toLowerCase();
        try {
            if (label.endsWith("h")) return 0;
            if (label.endsWith("d")) return Integer.parseInt(label.replace("d", "").trim());
            if (label.endsWith("w")) return Integer.parseInt(label.replace("w", "").trim()) * 7;
            if (label.endsWith("m")) return Integer.parseInt(label.replace("m", "").trim()) * 30;
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }
}
