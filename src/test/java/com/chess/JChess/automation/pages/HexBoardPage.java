package com.chess.JChess.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HexBoardPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public HexBoardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Open the App
    public void openGame() {
        driver.get("http://localhost:5173");
    }

    public void submitStartGameForm() {
        // Wait for the 'Start Battle' button to be clickable
        // Using XPath to find the button
        WebElement startButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Start Battle']"))
        );
        startButton.click();

        // Wait for the Board to appear (indicated by the Current Turn header)
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("current-turn-name")));
    }

    // 3. Click Hex
    public void clickHex(int q, int r, int s) {
        String hexId = "hex-" + q + "-" + r + "-" + s;
        WebElement hex = wait.until(ExpectedConditions.elementToBeClickable(By.id(hexId)));
        hex.click();
    }

    // 4. Check Piece
    public boolean isPiecePresent(int q, int r, int s) {
        String hexId = "hex-" + q + "-" + r + "-" + s;
        WebElement hexGroup = driver.findElement(By.id(hexId));
        String classAttribute = hexGroup.getAttribute("class");
        return classAttribute != null && classAttribute.contains("has-piece");
    }

    // 5. Get Turn
    public String getCurrentTurn() {
        WebElement turnIndicator = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("current-turn-name")));
        return turnIndicator.getText();
    }
}