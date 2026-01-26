package com.chess.JChess;

import com.chess.JChess.automation.pages.HexBoardPage;
import io.cucumber.java.After;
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
    private WebDriver driver;
    private HexBoardPage boardPage;
    private static final int DEMO_DELAY_MS = 1500; //for slowing down automation

    @Before
    public void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized"); // Open browser in full screen
        driver = new ChromeDriver(options);
        boardPage = new HexBoardPage(driver);
    }

    @After
    public void teardown() {
        slowDown();
        if (driver != null) {
            driver.quit();
        }
    }

    // --- HELPER METHOD TO PAUSE EXECUTION ---
    private void slowDown() {
        try {
            Thread.sleep(DEMO_DELAY_MS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Given("the game application is open")
    public void openApplication() {
        boardPage.openGame();
        slowDown(); // Wait so they see the start menu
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

        // Map ID to default Name
        String expectedName = expectedPlayer;
        if(expectedPlayer.equals("BLACK")) expectedName = "Player Black";
        if(expectedPlayer.equals("WHITE")) expectedName = "Player White";
        if(expectedPlayer.equals("RED"))   expectedName = "Player Red";

        Assert.assertEquals(expectedName, actualName);
    }
}