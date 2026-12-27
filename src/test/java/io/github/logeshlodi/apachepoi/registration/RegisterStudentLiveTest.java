package io.github.logeshlodi.apachepoi.registration;

import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.config.TestDataConfig;

/**
 * The same data-driven test as {@link RegisterStudentTest}, on the real form at demoqa.com.
 *
 * <p>Left out of the default build because a public site can change, go offline or show adverts
 * at any time. Run it with {@code ./mvnw verify -Plive}. A failure here usually means the site
 * changed, not that the code broke; the local test shows whether the code still works.
 */
@Test(groups = "live")
public class RegisterStudentLiveTest extends RegisterStudentTest {

    @Override
    protected String formUrl() {
        return TestDataConfig.formUrl();
    }

    @Override
    protected boolean usesLocalPage() {
        return false;
    }

    @Override
    protected String resultsFileName() {
        return "student-data-live-results.xlsx";
    }

    /**
     * demoqa.com shows an advert banner and a fixed footer that can cover the Submit button.
     * The original clicked the banner's close button ({@code close-fixedban}), which fails when no
     * advert is shown. Removing those elements works whether or not they are there.
     */
    @Override
    protected void prepareForm() {
        ((org.openqa.selenium.JavascriptExecutor) driver()).executeScript(
                "document.querySelectorAll('#fixedban, footer, iframe[id^=google_ads]')"
                        + ".forEach(e => e.remove());");
    }
}
