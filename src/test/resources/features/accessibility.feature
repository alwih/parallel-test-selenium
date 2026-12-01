@non_functional @a11y
Feature: Accessibility

  @positive
  Scenario: The login page has no WCAG A or AA violations
    Given I open the login page
    Then I should be on the login page
    And the page should have no accessibility violations

  @positive
  Scenario: The products page has no WCAG A or AA violations
    Given I open the login page
    When I log in as "standard_user"
    Then I should see the products page
    And the page should have no accessibility violations

  @positive
  Scenario: The cart page has no WCAG A or AA violations
    Given I open the login page
    And I log in as "standard_user"
    When I add the first 1 product to the cart
    And I open the cart
    Then I should see the cart page
    And the page should have no accessibility violations

  @positive
  Scenario: The checkout information page has no WCAG A or AA violations
    Given I open the login page
    And I log in as "standard_user"
    When I add the first 1 product to the cart
    And I open the cart
    And I start the checkout
    Then I should see the checkout information page
    And the page should have no accessibility violations

  @positive
  Scenario: The order overview has no WCAG A or AA violations
    Given I open the login page
    And I log in as "standard_user"
    When I add the first 1 product to the cart
    And I open the cart
    And I start the checkout
    And I continue with first name "Ada", last name "Lovelace" and postal code "12345"
    Then I should see the order overview
    And the page should have no accessibility violations

  @positive
  Scenario: The order confirmation has no WCAG A or AA violations
    Given I open the login page
    And I log in as "standard_user"
    When I add the first 1 product to the cart
    And I open the cart
    And I start the checkout
    And I continue with first name "Ada", last name "Lovelace" and postal code "12345"
    And I finish the order
    Then I should see the order confirmation
    And the page should have no accessibility violations
