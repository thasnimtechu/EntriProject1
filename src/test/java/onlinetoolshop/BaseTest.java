package onlinetoolshop;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.NoSuchElementException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

// ADD THIS IMPORT - WebDriverManager automatically handles drivers!
import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {
    protected WebDriver driver;
    protected Wait<WebDriver> wait;
    
    @BeforeClass
    public void initializeBrowser() {
        try {
            System.out.println("🚀 Initializing Browser with WebDriverManager...");
            
            // 🎯 AUTOMATIC DRIVER SETUP - No manual downloads needed!
            WebDriverManager.chromedriver().setup();
            
            // Use Chrome instead (more reliable than Firefox)
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--disable-notifications");
            
            driver = new ChromeDriver(options);
            System.out.println("✅ ChromeDriver initialized successfully");
            
            driver.get("https://practicesoftwaretesting.com/");
            System.out.println("✅ Navigated to: https://practicesoftwaretesting.com/");
            
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            
            // Create screenshots directory
           
            File screenshotsDir = new File("screenshots");
            if (!screenshotsDir.exists()) {
                boolean created = screenshotsDir.mkdirs();
                if (created) {
                    System.out.println("✅ Created screenshots directory");
                }
            }
            
            
            // Initialize FluentWait
            wait = new FluentWait<WebDriver>(driver)
                    .withTimeout(Duration.ofSeconds(30))
                    .pollingEvery(Duration.ofSeconds(2))
                    .ignoring(NoSuchElementException.class);
            
            System.out.println("✅ Browser setup completed successfully");
            takeScreenshot("initial_setup.png");
            
        } catch (Exception e) {
            System.out.println("❌ FAILED to initialize browser: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Browser initialization failed", e);
        }
    }
    
    public void takeScreenshot(String fileName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File("screenshots/" + fileName);
            FileHandler.copy(src, dest);
            System.out.println("📸 Screenshot saved: " + fileName);
        } catch (IOException e) {
            System.out.println("⚠ Could not save screenshot: " + e.getMessage());
        }
    }
    
    @AfterClass
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            System.out.println("🔚 Browser closed successfully");
        }
    }
}