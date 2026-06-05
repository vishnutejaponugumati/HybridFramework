package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class KeywordEngine {
    private final WebDriver driver;

    public KeywordEngine(WebDriver driver) {
        this.driver = driver;
    }

    public void click(By locator) {
        WebElement el = driver.findElement(locator);
        el.click();
    }

    public void type(By locator, String text) {
        WebElement el = driver.findElement(locator);
        el.clear();
        el.sendKeys(text);
    }

    public String getText(By locator) {
        return driver.findElement(locator).getText();
    }

    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}