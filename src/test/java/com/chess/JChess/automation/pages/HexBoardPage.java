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

    // ... existing code ...

    public void enterPlayerNames(String whiteName, String blackName, String redName) {
        // Find inputs by 'name' attribute
        WebElement whiteInput = driver.findElement(By.name("white"));
        WebElement blackInput = driver.findElement(By.name("black"));
        WebElement redInput = driver.findElement(By.name("red"));

        // Clear existing text and type new names
        whiteInput.clear();
        whiteInput.sendKeys(whiteName);

        blackInput.clear();
        blackInput.sendKeys(blackName);

        redInput.clear();
        redInput.sendKeys(redName);
    }

    public void clickStartButton() {
        WebElement startButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Start Battle']"))
        );
        startButton.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("current-turn-name")));
    }


    //Check if a specific hex is selected
    public boolean isHexSelected(int q, int r, int s) {
        String hexId = "hex-" + q + "-" + r + "-" + s;
        try {
            WebElement hex = driver.findElement(By.id(hexId));
            String classAttribute = hex.getAttribute("class");
            // React-hexgrid usually adds a 'selected' class
            return classAttribute != null && classAttribute.contains("selected");
        } catch (Exception e) {
            return false;
        }
    }



}