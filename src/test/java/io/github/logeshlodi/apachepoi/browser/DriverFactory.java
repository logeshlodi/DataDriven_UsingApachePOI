package io.github.logeshlodi.apachepoi.browser;

import java.time.Duration;
import java.util.List;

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

    /**
     * Chrome and Edge settings that make a first start reliable on build servers and in
     * containers, and change nothing a test can see:
     * <ul>
     *   <li>{@code --disable-dev-shm-usage}: write shared memory to /tmp. Linux CI machines and
     *       Docker give /dev/shm only 64 MB, and a full /dev/shm makes the page renderer hang
     *       ("Timed out receiving message from renderer").</li>
     *   <li>{@code --no-first-run}, {@code --no-default-browser-check}: skip the welcome pages
     *       a fresh browser profile would open.</li>
     * </ul>
     */
    private static final List<String> CHROMIUM_CI_ARGUMENTS =
            List.of("--disable-dev-shm-usage", "--no-first-run", "--no-default-browser-check");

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
                options.addArguments(CHROMIUM_CI_ARGUMENTS);
                yield new EdgeDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                // A fixed size, because a headless window has no screen to maximise to.
                options.addArguments("--window-size=1366,900");
                options.addArguments(CHROMIUM_CI_ARGUMENTS);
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
