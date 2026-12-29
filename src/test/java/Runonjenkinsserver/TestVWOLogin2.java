
package Runonjenkinsserver;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestVWOLogin2 {

    ChromeOptions options;
    WebDriver driver;

    private static final String SCREENSHOT_DIR = "screenshots";

    @BeforeSuite
    public void setup() {

        options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
    }

    @Test(
            enabled = true,
            priority = 2,
            groups = {"positive", "sanity", "stage"}
    )
    @Description("Verify that with Valid username and Valid password, Login is successful !!")
    public void TestValidLogin() {

        driver.get("https://app.vwo.com/#/login");

        driver.findElement(By.id("login-username"))
                .sendKeys("vemulaabhilash8433@gmail.com");

        driver.findElement(By.id("login-password"))
                .sendKeys("VAS1933@hyd");

        driver.findElement(By.id("js-login-btn"))
                .click();

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector("[data-qa='page-heading']")
                        )
                );

        // Assertions
        Assert.assertEquals(driver.getTitle(), "Dashboard");

        Assert.assertEquals(
                driver.getCurrentUrl(),
                "https://app.vwo.com/#/dashboard?accountId=815570"
        );

        // Logout
        driver.get("https://app.vwo.com/logout");
    }

    // Capture screenshot when TestNG test fails

    @AfterMethod
    public void captureScreenshotOnFailure(ITestResult result) {

        if (result.getStatus() == ITestResult.FAILURE) {

            try {

                // Capture screenshot from browser
                TakesScreenshot screenshot = (TakesScreenshot) driver;

                byte[] screenshotBytes =
                        screenshot.getScreenshotAs(OutputType.BYTES);

                // Create screenshot directory
                Path screenshotFolder = Paths.get(SCREENSHOT_DIR);

                Files.createDirectories(screenshotFolder);

                // Generate unique filename
                String timestamp = LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                );

                String screenshotName =
                        result.getName() + "_" + timestamp + ".png";

                Path screenshotPath =
                        screenshotFolder.resolve(screenshotName);

                // Save screenshot locally
                Files.write(screenshotPath, screenshotBytes);

                System.out.println(
                        "Screenshot saved: "
                                + screenshotPath.toAbsolutePath()
                );

                // Attach screenshot to Allure
                Allure.addAttachment(
                        "Screenshot on Failure - " + result.getName(),
                        "image/png",
                        new ByteArrayInputStream(screenshotBytes),
                        ".png"
                );

                System.out.println(
                        "Screenshot successfully attached to Allure report."
                );

            } catch (IOException | RuntimeException e) {

                System.out.println(
                        "Screenshot capture failed: " + e.getMessage()
                );
            }
        }
    }

    @AfterSuite
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
