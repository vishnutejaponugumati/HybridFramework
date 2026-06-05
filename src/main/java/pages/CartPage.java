package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CartPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Selectors (adapt if site markup differs)
    private final By cartItems = By.cssSelector(".cart_info tbody tr");
    private final By proceedToCheckoutBtn = By.cssSelector(".check_out"); // button/link text "Proceed To Checkout"
    private final By continueShoppingBtn = By.cssSelector(".btn.btn-default.check_out"); // fallback
    private final By removeItemBtn = By.cssSelector(".cart_quantity_delete");
    private final By totalAmount = By.cssSelector(".cart_total_price"); // adapt to actual selector

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /** Navigate to cart page (if not already there) */
    public void openCart() {
        driver.get("https://automationexercise.com/view_cart"); // site-specific URL
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartItems));
    }

    /** Return number of items currently in cart */
    public int getItemCount() {
        List<WebElement> items = driver.findElements(cartItems);
        return items.size();
    }

    /** Remove first item in cart (or specify index) */
    public void removeFirstItem() {
        wait.until(ExpectedConditions.elementToBeClickable(removeItemBtn)).click();
        // wait until cart updates
        wait.until(ExpectedConditions.invisibilityOfElementLocated(removeItemBtn));
    }

    /** Get displayed total amount as text (raw) */
    public String getTotalAmountText() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(totalAmount));
        return el.getText().trim();
    }

    /** Click proceed to checkout */
    public void proceedToCheckout() {
        // try common button first
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(proceedToCheckoutBtn));
            btn.click();
        } catch (Exception e) {
            // fallback: try alternative selector or navigate directly
            driver.get("https://automationexercise.com/checkout");
        }
        // wait for checkout page to load (checkout page should have a recognizable element)
        wait.until(ExpectedConditions.urlContains("/checkout"));
    }

    /** Convenience: ensure cart has at least one item, otherwise throw */
    public void ensureHasItems() {
        if (getItemCount() == 0) {
            throw new IllegalStateException("Cart is empty - cannot proceed to checkout");
        }
    }
}