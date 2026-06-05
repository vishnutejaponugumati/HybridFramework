Feature: E commerce end to end flow

  Background:
    Given user opens the application

  Scenario: Sign up new user with full details
    When user navigates to Signup page
    And user fills signup form with:
      | name        | Vishnu teja         |
      | email       | vishnu.teja${timestamp}@example.com |
      | password    | Password123!     |
      | firstName   | vishnu             |
      | lastName    | teja              |
      | company     | ACME Inc         |
      | address1    | 123 Main St      |
      | address2    | Apt 4B           |
      | country     | India    |
      | state       | Telangana       |
      | city        | Hyderabad      |
      | zipcode     | 500074            |
      | mobile      | +919876543210    |
    Then account should be created successfully

  Scenario: Login with created user and add products to cart and checkout
    Given user is logged in with email "${email}" and password "Password123!"
    When user searches and adds product "Blue Top" to cart
    And user adds product "Men Tshirt" to cart
    And user proceeds to checkout and places the order
    Then order should be placed successfully