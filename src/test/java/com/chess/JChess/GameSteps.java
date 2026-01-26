package com.chess.JChess;

import com.chess.JChess.automation.pages.HexBoardPage;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll; // Import this!
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class GameSteps {

    // 1. CHANGE: Static variable to keep browser open across multiple scenarios
    private static WebDriver driver;
    private HexBoardPage boardPage;
    private static final int DEMO_DELAY_MS = 1500;

    @Before
    public void setup() {
        // 2. CHANGE: Only initialize driver if it hasn't been started yet
        if (driver == null) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            driver = new ChromeDriver(options);
        }
        // We re-initialize the Page Object for every scenario to be safe
        boardPage = new HexBoardPage(driver);
    }

    // 3. CHANGE: This runs after EVERY scenario. We do NOT quit here.
    @After
    public void afterScenario() {
        // Just pause so we can see the result before the next test starts
        slowDown();
    }

    // 4. NEW: This runs only ONCE after ALL scenarios are finished
    @AfterAll
    public static void tearDownAll() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // --- HELPER METHOD ---
    private void slowDown() {
        try {
            Thread.sleep(DEMO_DELAY_MS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // --- STEPS ---

    @Given("the game application is open")
    public void openApplication() {
        // This is crucial: It refreshes the page to reset the state for the 2nd test
        boardPage.openGame();
        slowDown();
    }

    @When("I click Start Game with default names")
    public void startGame() {
        System.out.println("Clicking Start Battle button...");
        boardPage.submitStartGameForm();
        slowDown();
    }

    @When("I select the White Pawn at q={int}, r={int}, s={int}")
    public void selectPiece(int q, int r, int s) {
        System.out.println("Clicking start hex: " + q + "," + r + "," + s);
        boardPage.clickHex(q, r, s);
        slowDown();
    }

    @When("I move the piece to q={int}, r={int}, s={int}")
    public void movePiece(int q, int r, int s) {
        System.out.println("Clicking target hex: " + q + "," + r + "," + s);
        boardPage.clickHex(q, r, s);
        slowDown();
    }

    @Then("the pawn should be present at q={int}, r={int}, s={int}")
    public void verifyPiecePosition(int q, int r, int s) {
        Assert.assertTrue("Piece should be at target", boardPage.isPiecePresent(q, r, s));
    }

    @Then("the turn should switch to {string}")
    public void verifyTurn(String expectedPlayer) {
        String actualName = boardPage.getCurrentTurn();
        String expectedName = expectedPlayer;
        if(expectedPlayer.equals("BLACK")) expectedName = "Player Black";
        if(expectedPlayer.equals("WHITE")) expectedName = "Player White";
        if(expectedPlayer.equals("RED"))   expectedName = "Player Red";
        Assert.assertEquals(expectedName, actualName);
    }

    @When("I enter player names {string}, {string}, {string}")
    public void enterCustomNames(String white, String black, String red) {
        System.out.println("Entering names: " + white + ", " + black + ", " + red);
        boardPage.enterPlayerNames(white, black, red);
        slowDown();
    }

    @When("I click Start Game")
    public void clickStart() {
        System.out.println("Clicking Start Battle button...");
        boardPage.clickStartButton();
        slowDown();
    }

    @Then("the current turn should show {string}")
    public void verifyExactTurnName(String expectedName) {
        String actualName = boardPage.getCurrentTurn();
        Assert.assertEquals("Turn name did not match custom input", expectedName, actualName);
    }

    @When("I select the Black Pawn at q={int}, r={int}, s={int}")
    public void selectOpponentPiece(int q, int r, int s) {
        System.out.println("Attempting to select opponent piece: " + q + "," + r + "," + s);
        boardPage.clickHex(q, r, s);
        slowDown();
    }

    @Then("no piece should be selected")
    public void verifyNoSelection() {
        // We verify the previously interacting piece is NOT selected.
        // NOTE: In a real app, you might check if 'selectedHex' state is null.
        // For now, we check if the White Pawn (0,6,-6) is NOT highlighted.
        Assert.assertFalse("Piece should NOT be selected", boardPage.isHexSelected(0, 6, -6));
        // You can also check the Black Pawn we tried to click
        Assert.assertFalse("Opponent piece should NOT be selected", boardPage.isHexSelected(7, -2, -5));
    }

    @Then("the turn should still be {string}")
    public void verifyTurnDidNotChange(String expectedPlayer) {
        String actualName = boardPage.getCurrentTurn();

        String expectedName = expectedPlayer;
        if(expectedPlayer.equals("BLACK")) expectedName = "Player Black";
        if(expectedPlayer.equals("WHITE")) expectedName = "Player White";
        if(expectedPlayer.equals("RED"))   expectedName = "Player Red";

        Assert.assertEquals("Turn should NOT have changed", expectedName, actualName);
    }

}