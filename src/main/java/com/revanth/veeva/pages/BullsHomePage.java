package com.revanth.veeva.pages;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class BullsHomePage extends BasePage {

    @FindBy(css = "[data-testid='footer']")
    private WebElement footer;

    // Each <nav> inside the footer represents one link category (Team, Tickets, Shop, …)
    @FindBy(css = "[data-testid='footer'] nav")
    private List<WebElement> footerNavSections;

    public BullsHomePage(WebDriver driver) {
        super(driver);
    }

    public void scrollToFooter() {
        wait.until(ExpectedConditions.visibilityOf(footer));
        scrollToElement(footer);
        Log.logger.info("Scrolled to Bulls footer");
    }

    /**
     * Returns every footer link as [category, linkText, href].
     * jsFindText / jsFindAll replace By-based lookups to keep this class By-free.
     */
    public List<String[]> getFooterLinkDetails() {
        wait.until(ExpectedConditions.visibilityOfAllElements(footerNavSections));
        List<String[]> linkDetails = new ArrayList<>();

        for (WebElement nav : footerNavSections) {
            String category = jsFindText(nav, "h2");
            if (category.isEmpty()) category = "Uncategorized";

            List<WebElement> links = jsFindAll(nav, "[data-testid='footer-list-item'] a[href]");

            for (WebElement link : links) {
                String href = link.getAttribute("href");
                String text = link.getText().trim();
                if (href == null || href.isBlank() || href.equals("#")) continue;
                linkDetails.add(new String[]{category, text, href});
                Log.logger.info("Footer — Category: {}, Text: {}, URL: {}", category, text, href);
            }
        }

        Log.logger.info("Total footer links collected: {}", linkDetails.size());
        return linkDetails;
    }
}
