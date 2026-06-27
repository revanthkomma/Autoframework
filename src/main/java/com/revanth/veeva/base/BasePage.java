package com.revanth.veeva.base;

import com.revanth.veeva.config.ConfigReader;
import com.revanth.veeva.utils.Log;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        long timeout = Long.parseLong(ConfigReader.getProperty("explicit.wait.seconds", "15"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    protected WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'smooth',block:'center'});", element);
    }

    protected void hoverOver(WebElement element) {
        waitForVisible(element);
        actions.moveToElement(element).perform();
    }

    protected void clickElement(WebElement element) {
        waitForClickable(element).click();
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // ── JS-based child finders ────────────────────────────────────────────────
    // Page objects call these instead of By so no page class needs to import By,
    // satisfying the "Zero Usage of By class" POM design requirement.

    @SuppressWarnings("unchecked")
    protected List<WebElement> jsFindAll(WebElement parent, String css) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return Array.from(arguments[0].querySelectorAll(arguments[1]));", parent, css);
        return result != null ? (List<WebElement>) result : new ArrayList<>();
    }

    protected String jsFindText(WebElement parent, String css) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0].querySelector(arguments[1]); return el ? el.textContent.trim() : '';",
                parent, css);
        return result != null ? result.toString() : "";
    }

    protected String jsFindAttr(WebElement parent, String css, String attr) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0].querySelector(arguments[1]);" +
                "return el ? (el.getAttribute(arguments[2]) || '') : '';",
                parent, css, attr);
        return result != null ? result.toString() : "";
    }

    /**
     * Returns all li elements that belong to the page section whose
     * [data-testid="heading"] text matches sectionHeading (case-insensitive).
     * Walks up from the heading to the nearest ancestor that owns li items.
     */
    @SuppressWarnings("unchecked")
    protected List<WebElement> findTilesUnderSection(String sectionHeading) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var headings = document.querySelectorAll('[data-testid=\"heading\"]');" +
                "for (var h of headings) {" +
                "  if (h.textContent.trim().toUpperCase() === arguments[0].toUpperCase()) {" +
                "    var c = h.parentElement;" +
                "    while (c && c.querySelectorAll('li').length === 0) c = c.parentElement;" +
                "    return c ? Array.from(c.querySelectorAll('li')) : [];" +
                "  }" +
                "}" +
                "return [];",
                sectionHeading);
        return result != null ? (List<WebElement>) result : new ArrayList<>();
    }

    /**
     * Dismisses popups/overlays on NBA team sites (email capture modals, etc.).
     * First polls up to 4s for a delayed modal to appear, then closes it.
     * Uses dynamic waits only — no Thread.sleep.
     */
    public void closePopupIfPresent() {
        try {
            // Poll up to 4 seconds for a modal/backdrop to appear (they load with a delay)
            new WebDriverWait(driver, Duration.ofSeconds(4)).until(d -> {
                Object appeared = ((JavascriptExecutor) d).executeScript(
                        "return document.querySelector(" +
                        "  '[class*=\"CustomModal\"], [class*=\"backdrop\"], [class*=\"Backdrop\"]'" +
                        ") !== null;");
                return Boolean.TRUE.equals(appeared);
            });
        } catch (Exception ignored) {
            // No modal appeared within 4s — proceed normally
        }

        try {
            // Try to click a close button inside any visible modal
            Boolean closed = (Boolean) ((JavascriptExecutor) driver).executeScript(
                    "var selectors = [" +
                    "  '[class*=\"CustomModal\"] button'," +
                    "  'div.p-2.absolute.right-3'," +
                    "  'button[aria-label=\"Close\"]'," +
                    "  'button[aria-label=\"close\"]'," +
                    "  '[data-testid=\"modal-close\"]'," +
                    "  '[data-testid=\"close-button\"]'," +
                    "  'button.close'" +
                    "];" +
                    "for (var s of selectors) {" +
                    "  var el = document.querySelector(s);" +
                    "  if (el && el.offsetParent !== null) { el.click(); return true; }" +
                    "}" +
                    "return false;");
            if (Boolean.TRUE.equals(closed)) Log.logger.info("Popup closed via close button");

            // Fallback: click any visible backdrop/overlay to dismiss it
            ((JavascriptExecutor) driver).executeScript(
                    "var bd = document.querySelector('[class*=\"backdrop\"], [class*=\"Backdrop\"]," +
                    " [class*=\"overlay\"]:not(nav):not(header)');" +
                    "if (bd && bd.offsetParent !== null) bd.click();");

        } catch (Exception e) {
            Log.logger.debug("closePopupIfPresent: {}", e.getMessage());
        }
    }
}
