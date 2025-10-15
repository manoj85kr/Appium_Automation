package Utilities;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;

public class utility {
	AppiumDriver driver;

	public utility(AppiumDriver driver) {
		this.driver = driver;
	}

	public static void scrollToElement(AppiumDriver driver, String xpath) {
		JavascriptExecutor js = (JavascriptExecutor) driver;
		boolean canScrollMore = true;

		while (canScrollMore) {
			try {
				WebElement element = driver.findElement(AppiumBy.xpath(xpath));
				System.out.println("✅ Found element: " + xpath);
				element.click();
				break;
			} catch (NoSuchElementException e) {
				canScrollMore = (Boolean) js.executeScript("mobile: scrollGesture", Map.of("left", 100, "top", 500,
						"width", 900, "height", 1500, "direction", "down", "percent", 0.9));
			}
		}
	}

	public static void scrollToPaymentOnDelivery(AppiumDriver driver, By element) {
		boolean elementFound = false;
		int maxScrolls = 10; // limit to prevent infinite loop

		for (int i = 0; i < maxScrolls; i++) {
			try {
				// Try to find the element
				List<WebElement> elements = driver.findElements(element);
				if (!elements.isEmpty()) {
					WebElement paymentOnDelivery = elements.get(0);

					// Wait until it’s clickable
					WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
					wait.until(ExpectedConditions.elementToBeClickable(paymentOnDelivery));

					// Click the element
					paymentOnDelivery.click();
					System.out.println("✅ Found and clicked Payment on Delivery option");
					elementFound = true;
					break;
				}

				// Scroll down using mobile: scrollGesture
				JavascriptExecutor js = (JavascriptExecutor) driver;
				Map<String, Object> scrollParams = new HashMap<>();
				scrollParams.put("direction", "down");
				scrollParams.put("percent", 0.8);
				js.executeScript("mobile: scrollGesture", scrollParams);

				System.out.println("🔽 Scrolled down... attempt " + (i + 1));

			} catch (Exception e) {
				System.out.println("⚠️ Scroll attempt failed: " + e.getMessage());
			}
		}

		if (!elementFound) {
			System.out.println("❌ Payment on Delivery option not found after scrolling.");
		}
	}

	public static void scrollToElement(AppiumDriver driver, By locator) {
		boolean elementFound = false;
		int maxScrolls = 10;

		for (int i = 0; i < maxScrolls; i++) {
			List<WebElement> elements = driver.findElements(locator);

			if (!elements.isEmpty()) {
				WebElement element = elements.get(0);

				try {
					WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
					wait.until(ExpectedConditions.elementToBeClickable(element));
					element.click();
					System.out.println("✅ Element found and clicked: " + locator);
					elementFound = true;
					break;
				} catch (Exception e) {
					System.out.println("⚠️ Element found but not clickable yet: " + e.getMessage());
				}
			} else {
				// No element found — scroll down
				try {
					JavascriptExecutor js = (JavascriptExecutor) driver;
					Map<String, Object> scrollParams = new HashMap<>();
					scrollParams.put("direction", "down");
					scrollParams.put("percent", 0.8);
					js.executeScript("mobile: scrollGesture", scrollParams);
					System.out.println("🔽 Scrolled down... attempt " + (i + 1));
				} catch (Exception e) {
					System.out.println("⚠️ Scroll gesture failed: " + e.getMessage());
				}
			}
		}

		if (!elementFound) {
			System.out.println("❌ Element not found after scrolling: " + locator);
		}
	}

}
