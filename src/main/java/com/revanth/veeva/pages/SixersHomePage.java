package com.revanth.veeva.pages;

import com.revanth.veeva.base.BasePage;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SixersHomePage extends BasePage {

    // All slide navigation buttons in the content-hero carousel below the Tickets menu.
    // The carousel appends a hidden clone button at the end (aria-selected=null, empty text)
    // which is excluded by getActiveSlides().
    @FindBy(css = "button[data-testid='content-hero-navigation-button']")
    private List<WebElement> slideNavButtons;

    public SixersHomePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Returns only the visible, active slide buttons — filters out the hidden
     * clone that has null aria-selected and empty text content.
     */
    private List<WebElement> getActiveSlides() {
        wait.until(ExpectedConditions.visibilityOfAllElements(slideNavButtons));
        return slideNavButtons.stream()
                .filter(btn -> {
                    String ariaSelected = btn.getAttribute("aria-selected");
                    String text = btn.getText().trim();
                    return ariaSelected != null && !text.isEmpty();
                })
                .collect(Collectors.toList());
    }

    public int getSlideCount() {
        int count = getActiveSlides().size();
        Log.logger.info("Active slide count: {}", count);
        return count;
    }

    public List<String> getSlideTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement btn : getActiveSlides()) {
            try {
                String title = jsFindText(btn, "div[class*='tileHeroStoriesButtonTitle']");
                if (title.isEmpty()) title = btn.getText().trim().split("\n")[0];
                titles.add(title);
                Log.logger.info("Slide title: {}", title);
            } catch (Exception e) {
                titles.add("N/A");
            }
        }
        return titles;
    }

    /**
     * Measures auto-play duration of each active slide.
     * Clicks the slide to activate it, then waits for aria-selected to revert to "false".
     */
    public List<Long> getSlideDurations() {
        List<Long> durations = new ArrayList<>();
        List<WebElement> active = getActiveSlides();
        final String btnSel = "button[data-testid='content-hero-navigation-button']";

        for (int i = 0; i < active.size(); i++) {
            final int index = i;
            jsClick(active.get(i));
            long start = System.currentTimeMillis();
            try {
                wait.until(d -> {
                    Object result = ((JavascriptExecutor) d).executeScript(
                            "var btns = Array.from(document.querySelectorAll('" + btnSel + "'))" +
                            "  .filter(b => b.getAttribute('aria-selected') !== null && b.textContent.trim().length > 0);" +
                            "if (btns.length <= arguments[0]) return false;" +
                            "return btns[arguments[0]].getAttribute('aria-selected') === 'false';",
                            index);
                    return Boolean.TRUE.equals(result);
                });
                long durationSec = (System.currentTimeMillis() - start) / 1000;
                durations.add(durationSec);
                Log.logger.info("Slide {} duration: {}s", i + 1, durationSec);
            } catch (Exception e) {
                Log.logger.warn("Slide {} did not auto-advance within timeout", i + 1);
                durations.add(0L);
            }
        }
        return durations;
    }
}
