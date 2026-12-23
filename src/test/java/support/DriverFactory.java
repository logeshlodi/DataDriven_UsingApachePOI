package support;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates the browser for a test (Factory pattern): the test asks for "a browser" and this class
 * decides which one, from two settings.
 *
 * <ul>
 *   <li>{@code -Dbrowser=chrome|firefox|edge} (default chrome)</li>
 *   <li>{@code -Dheadless=true|false} (Maven runs headless by default, so tests also work on a
 *       build server with no screen; use {@code -Dheadless=false} to watch the browser)</li>
 * </ul>
 *
 * <p>No {@code System.setProperty("webdriver.chrome.driver", ...)} is needed: Selenium Manager,
 * built into Selenium since 4.6, finds or downloads the matching driver (and even the browser).
 *
 * <p>The original test loaded an ad-blocker extension from {@code ./Extension/AdblockPlus.crx}.
 * That file was never committed, so the test failed before the browser opened. The local practice
 * page has no adverts, and the live test removes demoqa's advert banner itself.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create() {
        String browser = System.getProperty("browser", "chrome").trim().toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

        WebDriver driver = switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                yield new FirefoxDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1366,900");
                yield new EdgeDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                // A fixed size, because a headless window has no screen to maximise to.
                options.addArguments("--window-size=1366,900");
                yield new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + browser + "'. Use chrome, firefox or edge.");
        };

        // No implicit wait: the tests use explicit waits (WebDriverWait), and mixing the two
        // makes timeouts add up in surprising ways.
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }
}
