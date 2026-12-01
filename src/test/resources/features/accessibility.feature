@non_functional @a11y
Feature: Accessibility

  @positive
  Scenario: The login page has no WCAG A or AA violations
    Given I open the login page
    Then I should be on the login page
    And the page should have no accessibility violations
