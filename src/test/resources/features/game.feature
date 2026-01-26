#Feature: 3-Player Chess Game Logic
#
#  Scenario: Start Game with Custom Player Names
#    Given the game application is open
#    When I enter player names "Player 1", "Player 2", "Player 3"
#    And I click Start Game
#    Then the current turn should show "Player 1"
#
#
##  Scenario: White Pawn moves forward successfully
##    Given the game application is open
##    When I click Start Game with default names
#
#    When I select the White Pawn at q=0, r=6, s=-6
#    And I move the piece to q=0, r=5, s=-5
#    Then the pawn should be present at q=0, r=5, s=-5
#    And the turn should switch to "Player 2"


Feature: 3-Player Chess Game Logic

  Scenario: Game Flow - Setup, Rules, Validations, and Movement
    # TEST CASE 1: Game is launching successfully
    Given the game application is open
    When I enter player names "Player 1", "Player 2", "Player 3"
    And I click Start Game
    Then the current turn should show "Player 1"

    # TEST CASE 2: Rule Enforcement (Wrong Turn)
    # Attempt to select a Black piece (q=7, r=-2, s=-5) during Player 1's turn
    When I select the Black Pawn at q=7, r=-2, s=-5
    Then no piece should be selected

    # TEST CASE 3: Deselection Logic
    # Click White Pawn, then click it again to deselect
    When I select the White Pawn at q=0, r=6, s=-6
    And I select the White Pawn at q=0, r=6, s=-6
    Then no piece should be selected

    # TEST CASE 4: Invalid Move Logic
    # Select White Pawn and try to jump to an unreachable tile (q=0, r=3, s=-3)
    When I select the White Pawn at q=0, r=6, s=-6
    And I move the piece to q=0, r=3, s=-3
    Then the pawn should be present at q=0, r=6, s=-6
    And the turn should still be "Player 1"

    # TEST CASE 5: Valid Move Logic (Success)
    # CRITICAL FIX: We must RE-SELECT the piece because Test Case 4 cleared the selection!
    When I select the White Pawn at q=0, r=6, s=-6
    And I move the piece to q=0, r=5, s=-5
    Then the pawn should be present at q=0, r=5, s=-5
    And the turn should switch to "Player 2"