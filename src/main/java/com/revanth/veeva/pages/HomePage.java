package com.revanth.veeva.pages;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class HomePage extends BasePage {

    // Warriors nav "Shop" top-level link → target="_blank", opens shop.warriors.com
    @FindBy(xpath = "//a[contains(@href,'shop.warriors.com') and not(contains(normalize-space(),'Warriors'))]")
    private WebElement shopLink;

    // The "…" overflow button that expands the secondary nav (News, Community, etc.)
    // Confirmed aria-label="Nav Item Button" from live page inspection
    @FindBy(css = "button[aria-label='Nav Item Button']")
    private WebElement newsMenuTrigger;

    // "News & Features" anchor revealed after hovering the overflow button
    // Confirmed href="/warriors/news" from live page inspection
    @FindBy(xpath = "//a[normalize-space()='News & Features' and contains(@href,'/news')]" +
            " | //a[normalize-space()='News & Features']")
    private WebElement newAndFeaturesLink;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void clickShop() {
        waitForVisible(shopLink);
        // JS click bypasses any popup/backdrop overlay that may intercept a regular click
        jsClick(shopLink);
        Log.logger.info("Clicked Shop link");
    }

    public void hoverOnNewsMenuItem() {
        hoverOver(newsMenuTrigger);
        Log.logger.info("Hovered on '...' overflow nav button");
    }

    /**
     * After hovering on the overflow button, the News & Features link becomes visible.
     * We use an Actions chain (move to element, then click) to keep the nav dropdown
     * open while clicking — avoids the dropdown closing if Selenium moves the mouse away.
     */
    public void clickNewAndFeatures() {
        // Wait for the dropdown link to appear
        wait.until(ExpectedConditions.visibilityOf(newAndFeaturesLink));
        // Chain: move to the link (keeps dropdown open) then click
        actions.moveToElement(newAndFeaturesLink).click().perform();
        Log.logger.info("Clicked News & Features");
    }

    public void switchToNewTab() {
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
        }
        Log.logger.info("Switched to tab: {}", driver.getCurrentUrl());
    }
}
