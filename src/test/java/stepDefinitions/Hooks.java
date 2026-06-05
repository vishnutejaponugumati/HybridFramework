package stepDefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import utils.DriverFactory;
import utils.ScreenshotUtil;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Hooks {

    @After
    public void afterScenario(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        try {
            // ensure default content and page ready
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(5))
                        .until(wd -> ((JavascriptExecutor) wd).executeScript("return document.readyState").equals("complete"));
            } catch (Exception ignored) {}

            if (scenario.isFailed()) {
                // hide common overlays before screenshot
                try {
                    ((JavascriptExecutor) driver).executeScript(
                        "document.querySelectorAll('.cookie-consent, .cookie-banner, .cc-window, .modal-backdrop, .newsletter-modal, .popup').forEach(e=>e.style.display='none');"
                    );
                } catch (Exception ignored) {}

                ScreenshotUtil.Result res = ScreenshotUtil.takeScreenshot(driver, scenario.getName());
                if (res != null && res.bytes != null) {
                    Allure.addAttachment("screenshot-" + scenario.getName(), new ByteArrayInputStream(res.bytes));
                    // also write page source for debugging
                    try {
                        Path out = Path.of("target", "debug-page-source-" + System.currentTimeMillis() + ".html");
                        Files.writeString(out, driver.getPageSource());
                    } catch (Exception ignored) {}
                }
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }
}