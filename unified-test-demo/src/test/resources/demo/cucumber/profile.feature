Feature: Profile

  Scenario: The user saves the profile
    Given I am on the profile page
    When I save the name "Alice" and the email "alice@example.com"
    Then I see "Saved Alice"

  Scenario Outline: An email is required
    Given I am on the profile page
    When I save the name "<name>" and the email ""
    Then the email is marked "Email is required"

    Examples:
      | name  |
      | Alice |
      | Bob   |

  @fails-on-purpose
  Scenario: The user looks for a missing button
    Given I am on the profile page
    When I click "No such button"

  @fails-on-purpose
  Scenario: A step outside the page fails
    Given I am on the profile page
    When something else goes wrong
