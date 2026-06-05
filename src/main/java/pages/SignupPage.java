package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * SignupPage - page object for the signup / account creation flow on automationexercise.com
 */
public class SignupPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By signupNameInput = By.name("name");
    private final By signupEmailInput = By.cssSelector("input[data-qa='signup-email']");
    private final By signupButton = By.cssSelector("button[data-qa='signup-button'], button#signup");

    private final By titleMrRadio = By.id("id_gender1");
    private final By titleMrsRadio = By.id("id_gender2");
    private final By passwordInput = By.id("password");
    private final By daysSelect = By.id("days");
    private final By monthsSelect = By.id("months");
    private final By yearsSelect = By.id("years");

    private final By firstNameInput = By.id("first_name");
    private final By lastNameInput = By.id("last_name");
    private final By companyInput = By.id("company");
    private final By address1Input = By.id("address1");
    private final By address2Input = By.id("address2");
    private final By countrySelect = By.id("country");
    private final By stateInput = By.id("state");
    private final By cityInput = By.id("city");
    private final By zipcodeInput = By.id("zipcode");
    private final By mobileNumberInput = By.id("mobile_number");
    private final By createAccountButton = By.cssSelector("button[data-qa='create-account'], button#create-account");

    private final By accountCreatedMessage = By.xpath("//*[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'account created')]");
    private final By continueButton = By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'continue') or contains(@class,'continue')]");
    private final By logoutLink = By.cssSelector("a[href='/logout']");
    private final By accountNameLink = By.cssSelector("a[href='/account'], .user-name, .account");

    public SignupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void startSignup(String name, String email) {
        waitUntilPageReady();
        WebElement nameEl = wait.until(ExpectedConditions.elementToBeClickable(signupNameInput));
        nameEl.clear();
        nameEl.sendKeys(name);

        WebElement emailEl = wait.until(ExpectedConditions.elementToBeClickable(signupEmailInput));
        emailEl.clear();
        emailEl.sendKeys(email);

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(signupButton));
        btn.click();

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(passwordInput),
                ExpectedConditions.visibilityOfElementLocated(firstNameInput)
        ));
    }

    public void fillAccountDetails(String password,
                                   String firstName,
                                   String lastName,
                                   String company,
                                   String address1,
                                   String address2,
                                   String country,
                                   String state,
                                   String city,
                                   String zipcode,
                                   String mobile,
                                   String day,
                                   String month,
                                   String year,
                                   boolean selectMr) {
        waitUntilPageReady();

        try {
            if (selectMr) {
                if (!driver.findElements(titleMrRadio).isEmpty()) driver.findElement(titleMrRadio).click();
            } else {
                if (!driver.findElements(titleMrsRadio).isEmpty()) driver.findElement(titleMrsRadio).click();
            }
        } catch (Exception ignored) {}

        if (password != null && !password.isBlank()) {
            WebElement pwd = wait.until(ExpectedConditions.elementToBeClickable(passwordInput));
            pwd.clear();
            pwd.sendKeys(password);
        }

        try {
            if (day != null && !day.isBlank() && !driver.findElements(daysSelect).isEmpty()) {
                new Select(driver.findElement(daysSelect)).selectByVisibleText(day);
            }
            if (month != null && !month.isBlank() && !driver.findElements(monthsSelect).isEmpty()) {
                new Select(driver.findElement(monthsSelect)).selectByVisibleText(month);
            }
            if (year != null && !year.isBlank() && !driver.findElements(yearsSelect).isEmpty()) {
                new Select(driver.findElement(yearsSelect)).selectByVisibleText(year);
            }
        } catch (Exception ignored) {}

        if (firstName != null && !firstName.isBlank()) {
            WebElement f = wait.until(ExpectedConditions.elementToBeClickable(firstNameInput));
            f.clear();
            f.sendKeys(firstName);
        }
        if (lastName != null && !lastName.isBlank()) {
            WebElement l = wait.until(ExpectedConditions.elementToBeClickable(lastNameInput));
            l.clear();
            l.sendKeys(lastName);
        }
        if (company != null && !company.isBlank() && elementPresent(companyInput)) {
            WebElement c = driver.findElement(companyInput);
            c.clear();
            c.sendKeys(company);
        }
        if (address1 != null && !address1.isBlank() && elementPresent(address1Input)) {
            WebElement a1 = driver.findElement(address1Input);
            a1.clear();
            a1.sendKeys(address1);
        }
        if (address2 != null && !address2.isBlank() && elementPresent(address2Input)) {
            WebElement a2 = driver.findElement(address2Input);
            a2.clear();
            a2.sendKeys(address2);
        }
        if (country != null && !country.isBlank() && elementPresent(countrySelect)) {
            try {
                new Select(driver.findElement(countrySelect)).selectByVisibleText(country);
            } catch (Exception e) {
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", driver.findElement(countrySelect), country);
                } catch (Exception ignored) {}
            }
        }
        if (state != null && !state.isBlank() && elementPresent(stateInput)) {
            WebElement s = driver.findElement(stateInput);
            s.clear();
            s.sendKeys(state);
        }
        if (city != null && !city.isBlank() && elementPresent(cityInput)) {
            WebElement cty = driver.findElement(cityInput);
            cty.clear();
            cty.sendKeys(city);
        }
        if (zipcode != null && !zipcode.isBlank() && elementPresent(zipcodeInput)) {
            WebElement z = driver.findElement(zipcodeInput);
            z.clear();
            z.sendKeys(zipcode);
        }
        if (mobile != null && !mobile.isBlank() && elementPresent(mobileNumberInput)) {
            WebElement m = driver.findElement(mobileNumberInput);
            m.clear();
            m.sendKeys(mobile);
        }

        try {
            WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(createAccountButton));
            createBtn.click();
        } catch (TimeoutException te) {
            try {
                WebElement alt = driver.findElement(By.xpath("//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'create account')]"));
                alt.click();
            } catch (Exception ignored) {}
        }

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(accountCreatedMessage),
                ExpectedConditions.visibilityOfElementLocated(logoutLink),
                ExpectedConditions.urlContains("/account")
        ));
    }

    public boolean waitForAccountCreated(long timeoutSeconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(accountCreatedMessage));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForAccountCreated() {
        return waitForAccountCreated(15);
    }

    public void clickContinueAfterSignup() {
        try {
            WebElement cont = wait.until(ExpectedConditions.elementToBeClickable(continueButton));
            cont.click();
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(logoutLink),
                    ExpectedConditions.visibilityOfElementLocated(accountNameLink),
                    ExpectedConditions.urlContains("/")
            ));
        } catch (Exception ignored) {}
    }

    public boolean isUserLoggedIn() {
        try {
            return !driver.findElements(logoutLink).isEmpty() || !driver.findElements(accountNameLink).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getAccountName() {
        try {
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(accountNameLink));
            return el.getText().trim();
        } catch (Exception e) {
            return null;
        }
    }

    private void waitUntilPageReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                    wd -> ((JavascriptExecutor) wd).executeScript("return document.readyState").equals("complete")
            );
        } catch (Exception ignored) {}
    }

    private boolean elementPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}