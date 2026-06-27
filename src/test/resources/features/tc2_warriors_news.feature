@CP @TC2
Feature: TC2 - Warriors News and Features Video Feeds

  Scenario: Count total video feeds and videos older than 3 days on News and Features page
    Given I navigate to the Warriors home page
    When I hover on the news menu item
    And I click on New and Features
    Then I count the total number of video feeds
    And I count and log video feeds that are at least 3 days old
