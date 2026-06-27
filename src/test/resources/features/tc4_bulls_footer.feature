@DP2 @TC4
Feature: TC4 - Bulls Footer Hyperlinks

  Scenario: Extract all footer hyperlinks to CSV and report duplicates
    Given I navigate to the Bulls home page
    When I scroll to the footer section
    Then I extract all footer hyperlinks into a CSV file
    And I report any duplicate hyperlinks found in the footer
