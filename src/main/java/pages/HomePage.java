package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * HomePage - lightweight page object for automationexercise.com
 *
 * Contains common navigation and quick checks used by step definitions.
 * Adjust selectors if the site markup changes.
 */
public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Primary selectors (adapt if site markup differs)
    private final By signupLoginLink = By.cssSelector("a[href='/login']");
    private final By loginLink = By.cssSelector("a[href='/login']"); // same page has login & signup
    private final By searchBox = By.id("search_product");
    private final By searchButton = By.id("submit_search");
    private final By cartLink = By.cssSelector("a[href='/view_cart']");
    private final By logoutLink = By.cssSelector("a[href='/logout']");
    private final By accountName = By.cssSelector("a[href='/account']"); // fallback: account/profile link
    private final By ProductLink = By.cssSelector("a[href='/products']");
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /** Open the site home page */
    public void openHome() {
        driver.get("https://automationexercise.com");
        wait.until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(searchBox),
            ExpectedConditions.visibilityOfElementLocated(signupLoginLink)
        ));
    }

    /** Navigate to the Signup / Login page */
    public void goToSignup() {
        wait.until(ExpectedConditions.elementToBeClickable(signupLoginLink)).click();
        // wait for login/signup page to load (signup form or login form)
        wait.until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[data-qa='signup-email']")),
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[data-qa='login-email']"))
        ));
    }

    /** Navigate to the Login page (alias) */
    public void goToLogin() {
        // site uses same page for signup/login; reuse goToSignup
        goToSignup();
        // ensure login form visible (if needed switch tabs via selector)
        // optional: click login tab if site shows separate tabs
        try {
            WebElement loginTab = driver.findElement(By.cssSelector("a[href='#login']"));
            if (loginTab.isDisplayed()) loginTab.click();
        } catch (Exception ignored) { }
    }

    /** Perform a product search using the header search box */
    public void search(String text) {
    	driver.findElement(ProductLink).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox)).clear();
        driver.findElement(searchBox).sendKeys(text);
        driver.findElement(searchButton).click();
        // wait for results area to appear
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("search"),
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".features_items, .product-list, .product-grid"))
        ));
    }

    public void goToCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1) Try common selectors (exact, partial, class, link text)
        By[] candidates = new By[] {
            By.cssSelector("a[href=\"/payment\"]"),
            By.cssSelector("a[href*='view_cart']"),
            By.cssSelector("a[href*='cart']"),
            By.linkText("Cart"),
            By.partialLinkText("Cart"),
            By.cssSelector("a[class*='cart'], a[class*='view_cart'], .cart-link, .shopping-cart")
        };

        for (By sel : candidates) {
            try {
                List<WebElement> els = driver.findElements(sel);
                if (!els.isEmpty()) {
                    WebElement el = els.get(0);
                    // wait until visible and clickable
                    wait.until(ExpectedConditions.visibilityOf(el));
                    removeBlockingOverlays(); // see helper below
                    try {
                        wait.until(ExpectedConditions.elementToBeClickable(el)).click();
                    } catch (Exception clickEx) {
                        // fallback to JS click
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                    }
                    wait.until(ExpectedConditions.urlContains("view_cart"));
                    return;
                }
            } catch (Exception ignored) {}
        }

        // 2) Fallback: navigate directly to cart URL
        try {
            driver.get("https://automationexercise.com/view_cart");
            wait.until(ExpectedConditions.urlContains("/view_cart"));
        } catch (Exception e) {
            throw new RuntimeException("Unable to navigate to cart using selectors or direct URL", e);
        }
    }

    // helper to hide common overlays that block clicks
    private void removeBlockingOverlays() {
        try {
            String script =
                "var selectors = ['.cookie-consent', '.cookie-banner', '.cc-window', '.modal-backdrop', '.newsletter-modal', '.popup'];" +
                "selectors.forEach(function(s){ var els = document.querySelectorAll(s); els.forEach(function(e){ e.style.display='none'; }); });";
            ((JavascriptExecutor) driver).executeScript(script);
        } catch (Exception ignored) {}
    }

    /** Return true if a logout link or account link is visible (user appears logged in) */
    public boolean isUserLoggedIn() {
        try {
            return !driver.findElements(logoutLink).isEmpty() || !driver.findElements(accountName).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /** Optional: get displayed account name if available */
    public String getAccountName() {
        try {
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(accountName));
            return el.getText().trim();
        } catch (Exception e) {
            return null;
        }
    }
}