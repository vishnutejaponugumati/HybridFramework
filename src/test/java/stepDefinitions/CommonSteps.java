package stepDefinitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import pages.*;
import utils.DriverFactory;
import utils.ScreenshotUtil;

import java.time.Instant;
import java.util.Map;

public class CommonSteps {

    private WebDriver driver;
    private HomePage home;
    private SignupPage signup;
    private LoginPage login;
    private ProductPage product;
    private CartPage cart;
    private CheckoutPage checkout;

    private static String generatedEmail;

    @io.cucumber.java.Before
    public void beforeScenario() {
        driver = DriverFactory.getDriver();
        home = new HomePage(driver);
        signup = new SignupPage(driver);
        login = new LoginPage(driver);
        product = new ProductPage(driver);
        cart = new CartPage(driver);
        checkout = new CheckoutPage(driver);
    }

    @Given("user opens the application")
    public void user_opens_the_application() {
        driver.get("https://automationexercise.com");
    }

    @When("user navigates to Signup page")
    public void user_navigates_to_signup_page() {
        home.goToSignup();
    }

    @When("user fills signup form with:")
    public void user_fills_signup_form_with(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        String emailTemplate = map.getOrDefault("email", "user+" + Instant.now().toEpochMilli() + "@example.com");
        String email = emailTemplate.contains("${timestamp}")
                ? emailTemplate.replace("${timestamp}", String.valueOf(Instant.now().toEpochMilli()))
                : emailTemplate;
        generatedEmail = email;
        String name = map.getOrDefault("name", "AutoUser");
        signup.startSignup(name, email);

        signup.fillAccountDetails(
                map.getOrDefault("password", "Password123!"),
                map.getOrDefault("firstName", "First"),
                map.getOrDefault("lastName", "Last"),
                map.getOrDefault("company", "Company"),
                map.getOrDefault("address1", "123 Main St"),
                map.getOrDefault("address2", ""),
                map.getOrDefault("country", "United States"),
                map.getOrDefault("state", "State"),
                map.getOrDefault("city", "City"),
                map.getOrDefault("zipcode", "000000"),
                map.getOrDefault("mobile", "+911234567890"),
                map.getOrDefault("day", "1"),
                map.getOrDefault("month", "January"),
                map.getOrDefault("year", "1990"),
                Boolean.parseBoolean(map.getOrDefault("selectMr", "true"))
        );
    }

    @Then("account should be created successfully")
    public void account_should_be_created_successfully() {
        boolean created = signup.waitForAccountCreated();
        if (!created) {
            captureScreenshot("signup_failed");
        }
        Assert.assertTrue(created, "Account creation confirmation not found");
        signup.clickContinueAfterSignup();
        boolean loggedIn = signup.isUserLoggedIn();
        Assert.assertTrue(loggedIn, "Expected user to be logged in after signup");
    }

    @Given("user is logged in with email {string} and password {string}")
    public void user_is_logged_in_with_email_and_password(String email, String password) {
        if ("${email}".equals(email) || email.contains("${email}")) {
            email = generatedEmail;
        }
        home.goToLogin();
        login.login(email, password);
        Assert.assertTrue(login.isLoggedIn(), "Login failed for " + email);
    }

    @When("user searches and adds product {string} to cart")
    public void user_searches_and_adds_product_to_cart(String productName) {
        home.search(productName);
        product.addProductToCartByName(productName);
        product.closeAddToCartModalIfPresent();
    }

    @When("user adds product {string} to cart")
    public void user_adds_product_to_cart(String productName) {
        user_searches_and_adds_product_to_cart(productName);
    }

    @When("user proceeds to checkout and places the order")
    public void user_proceeds_to_checkout_and_places_the_order() {
        home.goToCart();
        cart.ensureHasItems();
        cart.proceedToCheckout();
        checkout.fillBillingDetailsIfRequired(
                "John", "Doe", "ACME Inc", "123 Main St", "Apt 4B",
                "United States", "California", "Los Angeles", "90001", "+919876543210"
        );
        checkout.fillPaymentDetails("4111111111111111", "12", "2028", "123");
        checkout.placeOrder();
    }

    @Then("order should be placed successfully")
    public void order_should_be_placed_successfully() {
        boolean confirmed = checkout.isOrderConfirmed();
        if (!confirmed) captureScreenshot("order_failed");
        Assert.assertTrue(confirmed, "Order confirmation not found");
    }

    private String captureScreenshot(String name) {
        try {
            ScreenshotUtil.Result res = ScreenshotUtil.takeScreenshot(driver, name);
            if (res != null) return res.path.toAbsolutePath().toString();
        } catch (Exception ignored) {}
        return null;
    }
}