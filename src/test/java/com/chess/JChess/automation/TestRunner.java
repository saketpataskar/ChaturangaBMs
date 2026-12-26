package com.chess.JChess.automation;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "D:/CCD_Project/src/test/resources/features",
        glue = "com.chess.JChess",
        plugin = {"pretty", "html:target/cucumber-reports.html"}
)
public class TestRunner {
}