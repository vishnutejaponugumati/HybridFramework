package Automation.HybridFramework;

import io.qameta.allure.Allure;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.DriverFactory;
import utils.ScreenshotUtil;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/**
 * AbstractSeleniumRichfacesTestCase
 *
 * Lightweight base class providing:
 * - driver lifecycle helpers (uses DriverFactory)
 * - common utilities: capture screenshot (file + Allure attachment), wait for page ready,
 *   safe JS click, and a small sleep helper.
 *
 * Designed to be extended by step definition classes or TestNG/JUnit tests.
 */
public abstract class AbstractSeleniumRichfacesTestCase {

    protected WebDriver driver;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * Initialize driver for a test or scenario.
     * Call this from @Before / @BeforeMethod / @Before hooks as appropriate.
     */
    protected void initDriver() {
        if (driver == null) {
            driver = DriverFactory.getDriver();
            log.debug("WebDriver initialized: {}", driver);
        }
    }

    /**
     * Quit driver for a test or scenario.
     * Call this from @After / @AfterMethod / @After hooks as appropriate.
     */
    protected void quitDriver() {
        try {
            DriverFactory.quitDriver();
            driver = null;
            log.debug("WebDriver quit");
        } catch (Exception e) {
            log.warn("Error quitting WebDriver: {}", e.getMessage());
            driver = null;
        }
    }

    /**
     * Capture screenshot, save to target/screenshots and attach to Allure (if available).
     * Returns absolute path to saved file or null on failure.
     */
    protected String captureScreenshot(String name) {
        try {
            if (driver == null) {
                log.warn("captureScreenshot called but driver is null");
                return null;
            }

            // ensure default content and page ready before capture
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
            waitForPageReady(Duration.ofSeconds(5));

            ScreenshotUtil.Result res = ScreenshotUtil.takeScreenshot(driver, name);
            if (res == null) {
                log.warn("Screenshot util returned null for {}", name);
                return null;
            }

            // attach to Allure if available
            try {
                if (res.bytes != null && res.bytes.length > 0) {
                    Allure.addAttachment(Objects.requireNonNull(name), new ByteArrayInputStream(res.bytes));
                }
            } catch (Throwable t) {
                // don't fail test if Allure not present
                log.debug("Allure attach failed: {}", t.getMessage());
            }

            log.info("Screenshot saved: {}", res.path.toAbsolutePath());
            return res.path.toAbsolutePath().toString();
        } catch (Exception e) {
            log.error("Failed to capture screenshot {}: {}", name, e.getMessage());
            return null;
        }
    }

    /**
     * Wait until document.readyState == "complete" or timeout.
     */
    protected void waitForPageReady(Duration timeout) {
        try {
            long end = System.currentTimeMillis() + timeout.toMillis();
            while (System.currentTimeMillis() < end) {
                try {
                    Object state = ((JavascriptExecutor) driver).executeScript("return document.readyState");
                    if ("complete".equals(state)) return;
                } catch (Exception ignored) {}
                Thread.sleep(200);
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Perform a safe JavaScript click on an element reference.
     * Use when normal click is blocked by overlays or not clickable.
     */
    protected void jsClick(org.openqa.selenium.WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        } catch (Exception e) {
            log.warn("jsClick failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Small helper to sleep (avoid using in production tests; prefer explicit waits).
     */
    protected void sleepMillis(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Save current page source to target/debug-page-source-<ts>.html and return path.
     */
    protected Path savePageSourceForDebug() {
        try {
            if (driver == null) return null;
            String src = driver.getPageSource();
            Path out = Path.of("target", "debug-page-source-" + System.currentTimeMillis() + ".html");
            java.nio.file.Files.writeString(out, src);
            log.info("Saved page source to {}", out.toAbsolutePath());
            return out;
        } catch (Exception e) {
            log.warn("Failed to save page source: {}", e.getMessage());
            return null;
        }
    }
 // paste into base.AbstractSeleniumRichfacesTestCase (or another base class)
    protected void prepareForScreenshot() {
        try {
            // ensure driver exists
            if (driver == null) return;

            // switch to top-level frame/window
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}

            // wait for document ready
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(8))
                    .until(wd -> ((org.openqa.selenium.JavascriptExecutor) wd)
                        .executeScript("return document.readyState").equals("complete"));
            } catch (Exception ignored) {}

            // hide common overlays that may cover the page
            try {
                String hideScript =
                    "var selectors = ['.cookie-consent', '.cookie-banner', '.cc-window', '.modal-backdrop', '.newsletter-modal', '.popup', '.subscribe-modal'];" +
                    "selectors.forEach(function(s){ document.querySelectorAll(s).forEach(function(e){ e.style.display='none'; e.style.visibility='hidden'; }); });" +
                    "document.querySelectorAll('iframe').forEach(function(f){ try{ f.style.visibility='visible'; }catch(e){} });";
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(hideScript);
            } catch (Exception ignored) {}

            // ensure viewport is reasonable (useful for headless)
            try {
                driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            } catch (Exception ignored) {}

            // small pause to let UI settle (short and guarded)
            try { Thread.sleep(300); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        } catch (Throwable t) {
            // swallow to avoid breaking tests; log if you have a logger
            try { System.err.println("prepareForScreenshot failed: " + t.getMessage()); } catch (Exception ignored) {}
        }
    }
}