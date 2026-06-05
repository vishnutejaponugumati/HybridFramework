package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class CheckoutPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Billing / address selectors (adapt to actual site fields)
    private final By nameOnAddress = By.cssSelector("input[name='name']");
    private final By addressFirst = By.cssSelector("input[name='address1']");
    private final By addressSecond = By.cssSelector("input[name='address2']");
    private final By countrySelect = By.cssSelector("select[name='country']");
    private final By stateInput = By.cssSelector("input[name='state']");
    private final By cityInput = By.cssSelector("input[name='city']");
    private final By zipcodeInput = By.cssSelector("input[name='zipcode']");
    private final By mobileInput = By.cssSelector("input[name='mobile_number']");

    // Payment selectors (adapt to site)
    private final By nameOnCard = By.cssSelector("input[name='name_on_card']");
    private final By cardNumber = By.cssSelector("input[name='card_number']");
    private final By cvcInput = By.cssSelector("input[name='cvc']");
    private final By expiryMonth = By.cssSelector("input[name='expiry_month'], select[name='expiry_month']");
    private final By expiryYear = By.cssSelector("input[name='expiry_year'], select[name='expiry_year']");
    private final By payAndConfirmBtn = By.cssSelector("a[href='/payment']"); 
    private final By orderConfirmationMsg = By.xpath("//h2[contains(text(),'Payment')]");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Fill billing details if the checkout form is present */
    public void fillBillingDetailsIfRequired(String firstName, String lastName, String company,
                                             String addr1, String addr2, String country,
                                             String state, String city, String zipcode, String mobile) {
        // Wait for a known billing field; if not present, assume billing already saved
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(addressFirst));
            // fill fields defensively
            WebElement nameEl = driver.findElement(nameOnAddress);
            if (nameEl.getAttribute("value").isEmpty()) {
                nameEl.clear();
                nameEl.sendKeys(firstName + " " + lastName);
            }
            driver.findElement(addressFirst).clear();
            driver.findElement(addressFirst).sendKeys(addr1);

            if (isElementPresent(addressSecond)) {
                driver.findElement(addressSecond).clear();
                driver.findElement(addressSecond).sendKeys(addr2);
            }

            if (isElementPresent(countrySelect)) {
                try {
                    new Select(driver.findElement(countrySelect)).selectByVisibleText(country);
                } catch (Exception ignored) {
                    // some sites use custom dropdowns; try JS fallback
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", driver.findElement(countrySelect), country);
                }
            }

            if (isElementPresent(stateInput)) driver.findElement(stateInput).clear(); driver.findElement(stateInput).sendKeys(state);
            if (isElementPresent(cityInput)) driver.findElement(cityInput).clear(); driver.findElement(cityInput).sendKeys(city);
            if (isElementPresent(zipcodeInput)) driver.findElement(zipcodeInput).clear(); driver.findElement(zipcodeInput).sendKeys(zipcode);
            if (isElementPresent(mobileInput)) driver.findElement(mobileInput).clear(); driver.findElement(mobileInput).sendKeys(mobile);
        } catch (Exception e) {
            // billing form not present or already filled; continue
        }
    }

    /** Fill payment details (use test card numbers only if site supports it) */
    public void fillPaymentDetails(String cardNum, String expMonth, String expYear, String cvc) {
        // Wait for payment form or iframe; if iframe present, switch accordingly (not implemented here)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(cardNumber));
            driver.findElement(nameOnCard).clear();
            driver.findElement(nameOnCard).sendKeys("Test User");
            driver.findElement(cardNumber).clear();
            driver.findElement(cardNumber).sendKeys(cardNum);

            // expiry may be split or single inputs
            if (isElementPresent(expiryMonth)) {
                WebElement m = driver.findElement(expiryMonth);
                if ("select".equalsIgnoreCase(m.getTagName())) {
                    new Select(m).selectByVisibleText(expMonth);
                } else {
                    m.clear();
                    m.sendKeys(expMonth);
                }
            }
            if (isElementPresent(expiryYear)) {
                WebElement y = driver.findElement(expiryYear);
                if ("select".equalsIgnoreCase(y.getTagName())) {
                    new Select(y).selectByVisibleText(expYear);
                } else {
                    y.clear();
                    y.sendKeys(expYear);
                }
            }

            if (isElementPresent(cvcInput)) {
                driver.findElement(cvcInput).clear();
                driver.findElement(cvcInput).sendKeys(cvc);
            }
        } catch (Exception e) {
            // Payment form not present or handled externally; log and continue
        }
    }

    /** Place the order by clicking the confirm button */
    public void placeOrder() {
        // scroll to button and click
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(payAndConfirmBtn));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
            btn.click();
            // wait for confirmation
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(orderConfirmationMsg),
                    ExpectedConditions.urlContains("order")
            ));
        } catch (Exception e) {
            throw new RuntimeException("Failed to place order: " + e.getMessage(), e);
        }
    }

    /** Check whether order confirmation is visible */
    public boolean isOrderConfirmed() {
        try {
            return wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(orderConfirmationMsg),
                    ExpectedConditions.urlContains("order")
            )) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /** Utility: check presence without throwing */
    private boolean isElementPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}