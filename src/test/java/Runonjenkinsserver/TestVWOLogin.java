
package Runonjenkinsserver;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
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

public class TestVWOLogin {

    // Browser setup
    ChromeOptions options;
    WebDriver driver;

    // Screenshot storage directory
    private static final String SCREENSHOT_DIR = "screenshots";

    @BeforeSuite
    public void setUp() {

        options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
    }

    // Negative Test Case:
    // Verify login with invalid username and valid password

    @Test(priority = 1, groups = {"negative", "sanity", "reg"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC#1 - Verify that with Invalid username and Valid password, Login is not successful !!")
    public void TestInvalidLogin() {

        driver.get("https://app.vwo.com/#/login");

        driver.findElement(By.id("login-username"))
                .sendKeys("vemulaabhilash03@gmail.com");

        driver.findElement(By.id("login-password"))
                .sendKeys("VAS1933@hyd");

        driver.findElement(By.id("js-login-btn"))
                .click();

        WebElement errorMessage = driver.findElement(
                By.className("notification-box-description")
        );

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOf(errorMessage));

        String errorString = errorMessage.getText();

        Assert.assertEquals(
                errorString,
                "Your email, password, IP address or location did not match"
        );
    }

    // Capture screenshot whenever a TestNG test fails

    @AfterMethod
    public void captureScreenshotOnFailure(ITestResult result) {

        if (result.getStatus() == ITestResult.FAILURE) {

            try {

                // Capture browser screenshot
                TakesScreenshot screenshot = (TakesScreenshot) driver;

                byte[] screenshotBytes =
                        screenshot.getScreenshotAs(OutputType.BYTES);

                // Create screenshots directory if it does not exist
                Path screenshotFolder = Paths.get(SCREENSHOT_DIR);

                Files.createDirectories(screenshotFolder);

                // Generate unique screenshot filename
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
                        "Screenshot saved successfully: "
                                + screenshotPath.toAbsolutePath()
                );

                // Attach screenshot to Allure report
                Allure.addAttachment(
                        "Screenshot on Failure - " + result.getName(),
                        "image/png",
                        new ByteArrayInputStream(screenshotBytes),
                        ".png"
                );

                System.out.println(
                        "Screenshot attached successfully to Allure report."
                );

            } catch (IOException | RuntimeException e) {

                System.out.println(
                        "Unable to capture screenshot: " + e.getMessage()
                );
            }
        }
    }

    // Close browser after test suite execution

    @AfterSuite
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
