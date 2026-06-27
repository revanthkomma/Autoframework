@CP @TC1
Feature: TC1 - Warriors Shop Jackets

  Scenario: Extract all jacket details from Warriors Shop and store to file
    Given I navigate to the Warriors home page
    When I click on the Shop menu
    And I switch to the Warriors shop tab
    And I hover over the Men button
    And I click on Jackets
    Then I collect jacket details from all paginated pages
    And I save the jacket details to a text file
    And I attach the jacket file to the extent report
