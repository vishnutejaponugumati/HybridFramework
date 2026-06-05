package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Selectors (adapt if site markup changes)
    private final By loginEmail = By.cssSelector("input[data-qa='login-email'], input[name='email']");
    private final By loginPassword = By.cssSelector("input[data-qa='login-password'], input[name='password']");
    private final By loginButton = By.cssSelector("button[data-qa='login-button'], button[type='submit']");
    private final By logoutLink = By.cssSelector("a[href='/logout']");
    private final By loginError = By.xpath("//*[contains(text(),'Your email or password is incorrect') or contains(@class,'error')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /** Navigate to login area if not already visible */
    public void openLogin() {
        // The site uses the same page for signup/login; ensure login form visible
        if (driver.findElements(loginEmail).isEmpty()) {
            driver.get("https://automationexercise.com/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(loginEmail));
        }
    }

    /** Perform login with provided credentials */
    public void login(String email, String password) {
        openLogin();
        WebElement emailEl = wait.until(ExpectedConditions.elementToBeClickable(loginEmail));
        emailEl.clear();
        emailEl.sendKeys(email);

        WebElement pwdEl = wait.until(ExpectedConditions.elementToBeClickable(loginPassword));
        pwdEl.clear();
        pwdEl.sendKeys(password);

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        btn.click();

        // wait until either logout link appears or an error message is shown
        wait.until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(logoutLink),
            ExpectedConditions.visibilityOfElementLocated(loginError)
        ));
    }

    /** Return true if login succeeded (logout link visible) */
    public boolean isLoggedIn() {
        try {
            return !driver.findElements(logoutLink).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /** Return login error text if present */
    public String getLoginError() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(loginError)).getText().trim();
        } catch (Exception e) {
            return null;
        }
    }
}