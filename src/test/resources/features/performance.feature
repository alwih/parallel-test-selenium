@non_functional @performance
Feature: Performance

  @positive
  Scenario: Login of the performance glitch user completes within 8 seconds
    Given I open the login page
    When I log in as "performance_glitch_user" and wait for the products page
    Then the products page should have appeared within 8 seconds
