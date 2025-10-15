package appiumProject.Alladay;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.touch.WaitOptions;
import io.appium.java_client.touch.offset.PointOption;
import io.appium.java_client.AppiumBy;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.NoSuchElementException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScrollUtils {

	// parse bounds format: "[left,top][right,bottom]"
	private static int[] parseBounds(WebElement e) {
		String b = e.getAttribute("bounds"); // e.g. "[0,314][720,1464]"
		Pattern p = Pattern.compile("\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]");
		Matcher m = p.matcher(b);
		if (m.find()) {
			return new int[] { Integer.parseInt(m.group(1)), // left
					Integer.parseInt(m.group(2)), // top
					Integer.parseInt(m.group(3)), // right
					Integer.parseInt(m.group(4)) // bottom
			};
		}
		// fallback: full screen if not available
		org.openqa.selenium.Dimension size = ((AppiumDriver) ((RemoteWebElement) e).getWrappedDriver()).manage()
				.window().getSize();
		return new int[] { 0, 0, size.getWidth(), size.getHeight() };
	}

	// Try to get the primary scrollable element (RecyclerView, ScrollView,
	// ListView)
	private static WebElement findScrollable(AppiumDriver driver) {
		String[] classesToTry = { "androidx.recyclerview.widget.RecyclerView", "android.widget.ScrollView",
				"android.widget.ListView", "android.widget.HorizontalScrollView", "android.widget.FrameLayout" };

		for (String cls : classesToTry) {
			List<WebElement> list = driver.findElements(AppiumBy.className(cls));
			if (!list.isEmpty())
				return list.get(0);
		}
		// final fallback: any element with scrollable="true"
		List<WebElement> candidates = driver
				.findElements(AppiumBy.xpath("//*[(@scrollable='true' or @scrollable='true')]"));
		if (!candidates.isEmpty())
			return candidates.get(0);

		// nothing found
		return null;
	}

	// Find overlay (your "View Cart") if present; returns null if not found
	private static WebElement findBlockingOverlay(AppiumDriver driver) {
		List<WebElement> overlays = driver.findElements(
				AppiumBy.xpath("//*[contains(@content-desc,'View Cart') or contains(@text,'View Cart')]"));
		return overlays.isEmpty() ? null : overlays.get(0);
	}

	// The robust scroll-to-end method
	public static void scrollToEndRobust(AppiumDriver driver) throws InterruptedException {
		// 1) Try UiScrollable.scrollToEnd first (OS-level)
		try {
			driver.findElement(new AppiumBy.ByAndroidUIAutomator(
					"new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(20)"));
			System.out.println("✅ Scrolled to end via UiScrollable.scrollToEnd()");
			return;
		} catch (Exception e) {
			System.out.println(
					"ℹ️ UiScrollable.scrollToEnd failed or didn't finish — falling back to targeted scrolling.");
		}

		// 2) Find a scrollable container
		WebElement scrollable = findScrollable(driver);
		if (scrollable == null) {
			System.out.println("❌ No scrollable element found. Trying coordinate swipes on the screen as last resort.");
			coordinateFullScreenSwipes(driver);
			return;
		}

		// 3) Try mobile: scrollGesture on the scrollable element
		RemoteWebElement remoteScroll = (RemoteWebElement) scrollable;
		JavascriptExecutor js = (JavascriptExecutor) driver;
		boolean canScrollMore = true;
		int attempts = 0;
		while (canScrollMore && attempts < 40) {
			try {
				canScrollMore = (Boolean) js.executeScript("mobile: scrollGesture",
						Map.of("elementId", remoteScroll.getId(), "direction", "down", "percent", 0.85));
				System.out.println("scrollGesture -> canScrollMore: " + canScrollMore + " (attempt " + attempts + ")");
			} catch (Exception ex) {
				System.out.println(
						"⚠️ scrollGesture failed (likely overlay intercept). Falling back to safe coordinate swipe. "
								+ ex.getMessage());
				// fallback to swipe inside scroll bounds, above overlay
				safeSwipeInsideScroll(driver, scrollable);
			}
			attempts++;
			Thread.sleep(400);
		}

		System.out.println("⚠️ Finished scroll attempts. canScrollMore=" + canScrollMore + ", attempts=" + attempts);
	}

	// Swipe inside the scrollable's bounds avoiding overlay area
	private static void safeSwipeInsideScroll(AppiumDriver driver, WebElement scrollable) {
		int[] sB = parseBounds(scrollable);
		int left = sB[0], top = sB[1], right = sB[2], bottom = sB[3];
		int centerX = (left + right) / 2;

		// detect overlay and adapt startY
		WebElement overlay = findBlockingOverlay(driver);
		int startY;
		if (overlay != null) {
			int[] oB = parseBounds(overlay);
			int overlayTop = oB[1];
			// start just above overlay, but ensure we remain within scroll bounds
			startY = Math.max(top + 40, Math.min(bottom - 60, overlayTop - 10));
		} else {
			// start near bottom of the scrollable
			startY = Math.max(top + 40, bottom - 80);
		}
		int endY = Math.max(top + 40, top + (int) ((bottom - top) * 0.2)); // go up 60-80% of area

		// If startY is too close to endY, nudge values
		if (Math.abs(startY - endY) < 60) {
			endY = top + 40;
			startY = bottom - 80;
		}

		// Perform touch swipe
		TouchAction<?> swipe = new TouchAction<>((PerformsTouchActions) driver);
		swipe.press(PointOption.point(centerX, startY)).waitAction(WaitOptions.waitOptions(Duration.ofMillis(650)))
				.moveTo(PointOption.point(centerX, endY)).release().perform();

		System.out.println(String.format("Performed safe swipe inside scrollable: x=%d startY=%d -> endY=%d", centerX,
				startY, endY));
	}

	// Last-resort: full-screen coordinate swipes (avoid bottom overlay area if
	// present)
	private static void coordinateFullScreenSwipes(AppiumDriver driver) throws InterruptedException {
		org.openqa.selenium.Dimension size = driver.manage().window().getSize();
		int width = size.getWidth();
		int height = size.getHeight();
		int centerX = width / 2;

		// detect overlay top if present
		WebElement overlay = findBlockingOverlay(driver);
		int overlayTop = -1;
		if (overlay != null) {
			int[] oB = parseBounds(overlay);
			overlayTop = oB[1];
		}

		int startY = (overlayTop > 0) ? Math.max(50, overlayTop - 20) : (int) (height * 0.8);
		int endY = (int) (height * 0.3);

		for (int i = 0; i < 8; i++) {
			new TouchAction<>((PerformsTouchActions) driver).press(PointOption.point(centerX, startY))
					.waitAction(WaitOptions.waitOptions(Duration.ofMillis(700)))
					.moveTo(PointOption.point(centerX, endY)).release().perform();
			Thread.sleep(600);
			System.out.println("Full-screen swipe " + (i + 1) + " from " + startY + " to " + endY);
		}
	}

	public static void scrollUpAvoidOverlay(AppiumDriver driver) {
		Dimension size = driver.manage().window().getSize();
		int width = size.getWidth();
		int height = size.getHeight();

		// Overlay is at bottom (approx last 20% of screen)
		int startX = width / 2;
		int startY = (int) (height * 0.75); // swipe starts above overlay
		int endY = (int) (height * 0.25); // swipe upwards

		for (int i = 0; i < 6; i++) {
			new TouchAction<>((PerformsTouchActions) driver).press(PointOption.point(startX, startY))
					.waitAction(WaitOptions.waitOptions(Duration.ofMillis(800))).moveTo(PointOption.point(startX, endY))
					.release().perform();
			System.out.println("Swiped up (" + (i + 1) + ")");
		}
	}

}