package com.revanth.veeva.pages;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class JacketsPage extends BasePage {

    @FindBy(xpath = "//button[normalize-space(text())='Men'] | //nav//a[normalize-space(text())='Men']")
    private WebElement menMenu;

    @FindBy(linkText = "Jackets")
    private WebElement jacketsLink;

    // Each product card on the search/category results page
    @FindBy(css = "div.product-card.row")
    private List<WebElement> productCards;

    // Pagination: next-page control — three selector alternatives for resilience
    @FindBy(css = "a[aria-label='Next page'], [data-talos='paginationNext'], .pagination-next a")
    private List<WebElement> nextPageBtn;

    public JacketsPage(WebDriver driver) {
        super(driver);
    }

    public void hoverOnMenMenu() {
        hoverOver(menMenu);
        Log.logger.info("Hovered on Men menu");
    }

    public void clickJackets() {
        clickElement(jacketsLink);
        Log.logger.info("Clicked Jackets");
    }

    public boolean hasNextPage() {
        return !nextPageBtn.isEmpty()
                && nextPageBtn.get(0).isDisplayed()
                && nextPageBtn.get(0).isEnabled();
    }

    public void clickNextPage() {
        WebElement firstCard = productCards.get(0);
        clickElement(nextPageBtn.get(0));
        wait.until(ExpectedConditions.stalenessOf(firstCard));
        Log.logger.info("Navigated to next page");
    }

    /**
     * Collects [title, price, topSellerBadge] for every product card on the current page.
     * jsFindText() replaces By-based sub-element lookups to keep this class By-free.
     */
    public List<String[]> getJacketDetails() {
        wait.until(ExpectedConditions.visibilityOfAllElements(productCards));
        List<String[]> details = new ArrayList<>();

        for (WebElement card : productCards) {
            String title = jsFindText(card, "div.product-card-title a");
            if (title.isEmpty()) title = jsFindText(card, "a[data-talos='srpProductTitle']");
            if (title.isEmpty()) title = "N/A";

            String price = jsFindText(card, "[data-talos='srpProductPrice']");
            if (price.isEmpty()) price = jsFindText(card, ".product-price");
            if (price.isEmpty()) price = "N/A";

            String badge = jsFindText(card, "span.aspire-tag-label-wrap");

            details.add(new String[]{title, price, badge});
            Log.logger.debug("Jacket — title: {}, price: {}, badge: {}", title, price, badge);
        }

        Log.logger.info("Collected {} jacket details from current page", details.size());
        return details;
    }
}
