package appiumProject.Alladay;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import Utilities.utility;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.touch.WaitOptions;
import io.appium.java_client.touch.offset.PointOption;

public class aladayTestCase extends BaseTest {

	private static final String PHONE_NUMBER = "521626048";
	private static final String OTP_CODE = "1234";
	private static final int IMAGE_CLICK_COUNT = 3;
	private static final String LOCATION_PLACE = "International city";

	@Test(priority = 1)
	public void loginTest() {
		// Handle permission
		click(AppiumBy.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button"));

		implicitWait();

		for (int i = 0; i < IMAGE_CLICK_COUNT; i++) {
			driver.findElement(AppiumBy.xpath(
					"//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.ImageView"))
					.click();
		}

		// Country selection
		click(AppiumBy.xpath("//android.widget.EditText/android.view.View/android.widget.ImageView[2]"));
		click(AppiumBy.accessibilityId("United Arab Emirates (+971)"));

		// Phone number input
		click(AppiumBy.xpath("//android.widget.EditText"));
		sendKeys(AppiumBy.xpath("//android.widget.EditText"), PHONE_NUMBER);
		hideKeyboard();

		// Continue and OTP
		click(AppiumBy.accessibilityId("Continue"));
		click(AppiumBy.xpath("//android.widget.EditText"));
		sendKeys(AppiumBy.xpath("//android.widget.EditText"), OTP_CODE);
		click(AppiumBy.accessibilityId("Verify"));
		implicitWait();
	}

	@Test(dependsOnMethods = "loginTest")
	public void setLocation() {
		// Phone number input
		WebElement we = driver.findElement(AppiumBy.className(("android.widget.Button")));
		we.click();
		click(AppiumBy.xpath("//android.widget.EditText"));
		driver.findElement(AppiumBy.xpath("//android.widget.EditText")).clear();
		sendKeys(AppiumBy.xpath("//android.widget.EditText"), LOCATION_PLACE);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		WebElement cityElement = wait.until(ExpectedConditions
				.elementToBeClickable(AppiumBy.accessibilityId("International City - Dubai - United Arab Emirates")));
		cityElement.click();
		hideKeyboard();
		// Continue and OTP
		click(AppiumBy.xpath("//android.widget.Button[@content-desc=\"Pick Location\"]"));
		implicitWait();
	}

	@DataProvider(name = "productsProvider")
	public Object[][] productsProvider() {
		return new Object[][] { { "oil" }, { "sugar" }, { "milk" }, { "coffee" } };
	}

//	@Test(dependsOnMethods = "setLocation", dataProvider = "productsProvider")
//	public void searchOption(String prod) {
//		String products = prod;
//		boolean status = false;
//		implicitWait();
//		click(AppiumBy.xpath(
//				"//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View[2]"));
//		click(AppiumBy.xpath("//android.widget.EditText"));
//		driver.findElement(AppiumBy.xpath("//android.widget.EditText")).clear();
//		driver.findElement(AppiumBy.xpath("//android.widget.EditText")).sendKeys(products);
//		hideKeyboard();
//		WebElement scrollView = driver.findElement(AppiumBy.xpath("//android.widget.ScrollView"));
//		JavascriptExecutor js = (JavascriptExecutor) driver;
//		Set<WebElement> imageViewsSet = new HashSet<>();
//		boolean canScrollMore = true;
//		while (canScrollMore) {
//			List<WebElement> currentImages = driver.findElements(AppiumBy.className("android.widget.ImageView"));
//			imageViewsSet.addAll(currentImages); // avoid duplicates
//			canScrollMore = (Boolean) js.executeScript("mobile: scrollGesture",
//					Map.of("elementId", ((RemoteWebElement) scrollView).getId(), "direction", "down", "percent", 0.9));
//		}
//		System.out.println("Total unique ImageViews found: " + imageViewsSet.size());
//		for (WebElement img : imageViewsSet) {
//			String desc = img.getAttribute("content-desc");
//			System.out.println("Products are :" + desc);
//			if (desc != null && desc.toLowerCase().replaceAll("\\s+", " ").contains(products.toLowerCase().trim())) {
//				status = true;
//				break;
//			}
//		}
//		System.out.println(products + " Related Products is Available : " + status);
//		((AndroidDriver) driver).pressKey(new KeyEvent().withKey(AndroidKey.BACK));
//	}

	@Test(dependsOnMethods = "setLocation")
	public void addToCartForCheckout() {
		Set<String> cart = new HashSet<String>();
		boolean status = false;
		String prod1 = "";
		String prod2 = "";
		String prod3 = "";
		boolean canScrollMore = true;
		implicitWait();
		click(AppiumBy.xpath(
				"//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View[2]"));
		click(AppiumBy.xpath("//android.widget.EditText"));
		driver.findElement(AppiumBy.xpath("//android.widget.EditText")).clear();
		driver.findElement(AppiumBy.xpath("//android.widget.EditText")).sendKeys("cofee");
		hideKeyboard();
		WebElement scrollView = driver.findElement(
				AppiumBy.xpath("//android.widget.ScrollView | //androidx.recyclerview.widget.RecyclerView"));
		try {
			List<WebElement> addedCart = driver.findElements(AppiumBy.xpath("//android.widget.ImageView"));
			for (WebElement we : addedCart) {
				try {
					cart.add(we.getAttribute("content-desc"));
					String[] values = we.getAttribute("content-desc").split("\n");
					prod1 = values[0];
					prod2 = values[1];
					prod3 = values[2];
					if (driver.findElement(AppiumBy.xpath("//android.widget.ImageView[@content-desc=\"" + prod1 + "\n"
							+ prod2 + "\n" + prod3 + "\"]/android.view.View[2]")).isDisplayed()) {
						status = true;
					}
					utility.scrollToElement(driver, "//android.widget.ImageView[@content-desc=\"" + prod1 + "\n" + prod2
							+ "\n" + prod3 + "\"]/android.view.View[2]");

				} catch (Exception e) {
					System.out.println("element is not visible !!!!");
					if (status) {
						List<WebElement> overlays = driver
								.findElements(AppiumBy.xpath("//*[contains(@content-desc,'View Cart')]"));
						System.out.println("Overlay count: " + overlays.size());
						// call in your test
						ScrollUtils.scrollToEndRobust(driver);
						driver.findElement(new AppiumBy.ByAndroidUIAutomator(
								"new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(10)"));
						ScrollUtils.scrollUpAvoidOverlay(driver);
						utility.scrollToElement(driver, "//android.widget.ImageView[@content-desc=\"" + prod1 + "\n"
								+ prod2 + "\n" + prod3 + "\"]/android.view.View[2]");
					}
				}
			}
		} catch (Exception e) {
			canScrollMore = false;
			System.out.println("⚠️ Scroll view not found, stopping scroll.");
		}

		click(AppiumBy.xpath("//*[contains(@content-desc,'View Cart')]"));
		utility.scrollToElement(driver, AppiumBy.xpath("//*[contains(@content-desc,'Proceed to Checkout')]"));
		JavascriptExecutor js = (JavascriptExecutor) driver;
		boolean canScrollMores = true;
		while (canScrollMores) {
			canScrollMores = (Boolean) js.executeScript("mobile: scrollGesture",
					Map.of("left", 100, "top", 200, "width", 500, "height", 1200, "direction", "down", "percent", 0.9));
		}
		utility.scrollToElement(driver,
				AppiumBy.xpath("//android.widget.RadioButton[@resource-id=\"basic-paymentOnDelivery\"]"));
		utility.scrollToElement(driver, AppiumBy.xpath("//*[contains(@text, 'Complete order')]"));
		utility.scrollToElement(driver,
				AppiumBy.xpath("//android.view.View[@content-desc=\"Order Placed Successfully!\"]"));
		// Go back after adding products
		((AndroidDriver) driver).pressKey(new KeyEvent().withKey(AndroidKey.BACK));
	}
}