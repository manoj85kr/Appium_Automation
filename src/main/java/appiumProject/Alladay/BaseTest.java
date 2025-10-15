package appiumProject.Alladay;

import java.net.MalformedURLException;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.remote.MobileCapabilityType;

import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class BaseTest {
	public AppiumDriver driver;
	public static final Duration WAIT_TIMEOUT = Duration.ofSeconds(30);
	public static final Duration WAIT_TIMEOUT_THREAD = Duration.ofSeconds(10);

	@BeforeClass
	public void setUp() throws MalformedURLException {
		// Setting desired capabilities for the android device with details like device
		// name, version, etc
		// Since we are using the TestGrid Real device cloud we have copied the
		// capabilities from the device
		DesiredCapabilities capabilities = new DesiredCapabilities();
		capabilities.setCapability("deviceName", "mi A3");
		capabilities.setCapability("platformVersion", "11");
		capabilities.setCapability("platformName", "android");
		capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");
		capabilities.setCapability("udid", "192.168.1.9:5555");
		capabilities.setCapability("appPackage", "com.aladay.userapp");
		capabilities.setCapability("appActivity", "com.aladay.userapp.MainActivity");
		driver = new AndroidDriver(new URL("http://127.0.0.1:4723/"), capabilities);
	}

	@AfterClass
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

	public void click(By locator) {
		WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
		try {
			// First wait for the element to be present in the DOM
			WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

			// Then wait until it becomes clickable
			element = wait.until(ExpectedConditions.elementToBeClickable(locator));

			element.click();
		} catch (Exception e) {
			System.err.println("❌ Failed to click element: " + locator + " | Reason: " + e.getMessage());
			throw e; // rethrow so test fails if really not found
		}
	}

	public boolean waitElement(By locator) {
		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30)); // longer timeout
			wait.until(ExpectedConditions.presenceOfElementLocated(locator));
			wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
			return true;
		} catch (Exception e) {
			System.err.println("⚠️ Element not found within timeout: " + locator);
			return false;
		}
	}

	public void sendKeys(By locator, String value) {
		WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		element.clear();
		element.sendKeys(value);
	}

	public void hideKeyboard() {
		try {
			((AndroidDriver) driver).hideKeyboard();
		} catch (Exception e) {
			// Keyboard might not be visible, which is fine
		}
	}

	public void implicitWait() {
		try {
			Thread.sleep(WAIT_TIMEOUT_THREAD);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
