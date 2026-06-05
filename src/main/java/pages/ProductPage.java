package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
// import statements needed
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
public class ProductPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Common selectors used for product listing and add-to-cart modal
    private final By productCards = By.cssSelector(".product-image-wrapper, .single-products");
    private final By productTitleInCard = By.cssSelector(".productinfo p, .product-name, .title");
    private final By addToCartBtnInCard = By.xpath(".//a[contains(text(),'Add to cart') or contains(@class,'add-to-cart')]");
    private final By viewProductLink = By.xpath(".//a[contains(text(),'View Product') or contains(@href,'product_details')]");
    private final By modalContinueBtn = By.cssSelector(".btn.btn-success.close-modal, .btn.btn-default.close-modal, .modal-footer .btn");
    private final By modalCloseBtn = By.cssSelector(".modal .close, .close-modal");
    private final By cartBadge = By.cssSelector(".cart_quantity, .cart-count, .badge");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }


    public void addOnProductDetailsPage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // candidate selectors for Add to cart on product details page
        By[] addSelectors = new By[] {
            By.xpath("//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'add to cart')]"),
            By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'add to cart')]"),
            By.cssSelector("button.add-to-cart, button.btn-add-to-cart, a.add-to-cart"),
            By.xpath("//button[contains(@class,'add-to-cart') or contains(@class,'cart')]")
        };

        WebElement addBtn = null;
        for (By sel : addSelectors) {
            try {
                addBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(sel));
                if (addBtn != null) break;
            } catch (Exception ignored) {}
        }

        if (addBtn == null) {
            // debug artifacts
            try {
                Files.writeString(Paths.get("target/debug-page-source.html"), driver.getPageSource(), StandardCharsets.UTF_8);
            } catch (Exception ignored) {}
            throw new TimeoutException("Add to cart button not found on product details page using known selectors");
        }

        // ensure no overlay blocks the button
        removeBlockingOverlays();

        // scroll into view
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", addBtn);

        // wait until clickable and try click; fallback to JS click
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();
        } catch (Exception e) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);
            } catch (Exception ex) {
                // final fallback: try to find clickable child (like input) and click
                try {
                    List<WebElement> clickableChildren = addBtn.findElements(By.xpath(".//button|.//a|.//input"));
                    if (!clickableChildren.isEmpty()) {
                        clickableChildren.get(0).click();
                    } else {
                        throw new RuntimeException("Failed to click Add to cart button", ex);
                    }
                } catch (Exception finalEx) {
                    throw new RuntimeException("Failed to click Add to cart button after multiple attempts", finalEx);
                }
            }
        }

        // wait for confirmation modal or cart badge
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal, .cart-modal, .added-to-cart, .cart-count, .cart_quantity")),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".btn.btn-success, .continue-shopping, .modal-footer .btn"))
            ));
        } catch (Exception ignored) {}
    }
    /** Add product to cart by product name from search results or listing */
    public void addProductToCartByName(String productName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(productCards));
        List<WebElement> cards = driver.findElements(productCards);

        for (WebElement card : cards) {
            try {
                WebElement titleEl = card.findElement(productTitleInCard);
                String title = titleEl.getText().trim();
                if (title.equalsIgnoreCase(productName) || title.contains(productName)) {
                    // Try to click Add to cart inside the card
                    try {
                        WebElement addBtn = card.findElement(addToCartBtnInCard);
                        scrollIntoView(addBtn);
                        wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();
                    } catch (Exception e) {
                        // fallback: open product details and click add there
                        WebElement view = card.findElement(viewProductLink);
                        scrollIntoView(view);
                        view.click();
                        addOnProductDetailsPage();
                    }
                    // wait for modal or cart update
                    waitForAddToCartResult();
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        // If not found in cards, try direct product page search by name in page
        openProductByNameFallback(productName);
        addOnProductDetailsPage();
        waitForAddToCartResult();
    }


    /** Close add-to-cart modal if present (Continue Shopping) */
    public void closeAddToCartModalIfPresent() {
        try {
            // try common modal continue button
            WebElement cont = wait.until(ExpectedConditions.elementToBeClickable(modalContinueBtn));
            cont.click();
            wait.until(ExpectedConditions.invisibilityOf(cont));
        } catch (Exception e) {
            // try close icon
            try {
                WebElement close = driver.findElement(modalCloseBtn);
                if (close.isDisplayed()) {
                    close.click();
                }
            } catch (Exception ignored) { }
        }
    }

    /** Wait for either modal or cart badge update after adding to cart */
    private void waitForAddToCartResult() {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(modalContinueBtn),
                ExpectedConditions.visibilityOfElementLocated(cartBadge)
            ));
        } catch (Exception ignored) { }
    }

    /** Fallback: open product details by searching for a link that contains the product name */
    private void openProductByNameFallback(String productName) {
        try {
            By link = By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" +
                    productName.toLowerCase() + "') and (contains(@href,'product') or contains(@href,'product_details'))]");
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(link));
            scrollIntoView(el);
            el.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-information, .product-details")));
        } catch (Exception ignored) { }
    }
    private void removeBlockingOverlays() {
        try {
            // common cookie/consent or promo selectors
            By[] overlays = new By[] {
                By.cssSelector(".cookie-consent, .cookie-banner, .cc-window, .newsletter-modal, .modal-backdrop"),
                By.cssSelector(".popup, .promo-modal, .subscribe-modal")
            };
            for (By o : overlays) {
                List<WebElement> els = driver.findElements(o);
                for (WebElement el : els) {
                    try {
                        if (el.isDisplayed()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].style.display='none';", el);
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}
    }
    /** Utility: scroll element into view */
    private void scrollIntoView(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        } catch (Exception ignored) { }
    }
}