package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public final class DriverFactory {
    private static WebDriver driver;

    private DriverFactory() {}

    public static WebDriver getDriver() {
        if (driver == null) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions opts = new ChromeOptions();
            opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
            opts.addArguments("--window-size=1920,1080");
           // opts.addArguments("--headless=new"); // or remove for headed runs
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver(opts);
        }
        return driver;
    }

    public static void quitDriver() {
        try {
            if (driver != null) {
                driver.quit();
                driver = null;
            }
        } catch (Exception ignored) {
            driver = null;
        }
    }
}