@DP1 @TC3
Feature: TC3 - Sixers Tickets Carousel Slides Validation

  Scenario: Validate ticket slides count, titles and durations against test data
    Given I navigate to the Sixers home page
    When I locate the carousel slides below the Tickets menu
    Then the number of slides should match the expected count from test data
    And each slide title should match the expected titles from test data
    And each slide duration should match the expected duration from test data
