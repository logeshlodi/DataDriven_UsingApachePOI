package io.github.logeshlodi.apachepoi.registration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import io.github.logeshlodi.apachepoi.browser.DriverFactory;
import io.github.logeshlodi.apachepoi.browser.PracticeFormServer;
import io.github.logeshlodi.apachepoi.config.TestDataConfig;
import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * Data-driven Selenium test: every row of the STUDENT_DATA sheet fills in the student
 * registration form once, and the result (PASS or FAIL) is written back to Excel.
 *
 * <p>This is the original example of the repository, rewritten as a TestNG test:
 * <ul>
 *   <li>A {@link DataProvider} reads the sheet, and TestNG runs the test once per row. Each row is
 *       its own test in the report, so one bad row no longer hides the others.</li>
 *   <li>The page is opened fresh for every row. The old loop found the fields once, before the
 *       loop, and never closed the "Thanks" dialog, so a second row would have failed.</li>
 *   <li>An explicit wait waits for the dialog. The old {@code findElement} threw an exception when
 *       the dialog was missing, so the FAIL branch could never run.</li>
 *   <li>Results go to a copy under {@code target/test-results}. The old code saved into the test
 *       data file itself, so every run changed a file in Git.</li>
 * </ul>
 *
 * <p>By default the test uses a local copy of the form ({@link PracticeFormServer}), so it runs
 * offline and in CI. {@link RegisterStudentLiveTest} runs the same steps on demoqa.com.
 */
@Test(groups = "browser")
public class RegisterStudentTest {

    private static final Logger LOG = LogManager.getLogger(RegisterStudentTest.class);
    private static final String THANKS = "Thanks for submitting the form";

    private PracticeFormServer formServer;
    private WebDriver driver;
    private WebDriverWait wait;
    private ExcelUtils resultsWorkbook;
    private Path resultsFile;

    /** Reads every non-blank row of the sheet. TestNG calls the test once per returned row. */
    @DataProvider(name = "students")
    public static Object[][] students() throws IOException {
        List<Object[]> studentRows = new ArrayList<>();
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(TestDataConfig.testDataFile().toString(), TestDataConfig.SHEET_STUDENT_DATA);
            for (int row = 1; row <= excel.getRowCountInSheet(); row++) {
                Map<String, String> rowValues = excel.getRowData(row);
                if (rowValues.values().stream().anyMatch(value -> !value.isEmpty())) {
                    studentRows.add(new Object[] {StudentRecord.fromRow(row, rowValues)});
                }
            }
        }
        return studentRows.toArray(Object[][]::new);
    }

    // alwaysRun = true: setup and teardown also run when Maven selects tests by group.
    @BeforeClass(alwaysRun = true)
    public void setUp() throws IOException {
        if (usesLocalPage()) {
            formServer = PracticeFormServer.start();
        }
        resultsFile = TestDataConfig.resultsFile(resultsFileName());
        Files.createDirectories(resultsFile.toAbsolutePath().getParent());
        Files.copy(TestDataConfig.testDataFile(), resultsFile, StandardCopyOption.REPLACE_EXISTING);
        resultsWorkbook = new ExcelUtils();
        resultsWorkbook.setExcelFile(resultsFile.toString(), TestDataConfig.SHEET_STUDENT_DATA);

        driver = DriverFactory.create();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test(dataProvider = "students")
    public void registerStudent(StudentRecord student) {
        driver.get(formUrl());
        prepareForm();

        driver.findElement(By.id("firstName")).sendKeys(student.firstName());
        driver.findElement(By.id("lastName")).sendKeys(student.lastName());
        driver.findElement(By.id("userEmail")).sendKeys(student.email());
        selectGender(student.gender());
        driver.findElement(By.id("userNumber")).sendKeys(student.mobile());
        driver.findElement(By.id("currentAddress")).sendKeys(student.address());
        click(driver.findElement(By.id("submit")));

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));

        // Soft assertions check every value and then report all differences together,
        // instead of stopping at the first one.
        SoftAssert softly = new SoftAssert();
        softly.assertEquals(title.getText().trim(), THANKS, "dialog title");
        softly.assertEquals(submitted("Student Name"), student.fullName(), "Student Name");
        softly.assertEquals(submitted("Student Email"), student.email(), "Student Email");
        softly.assertEquals(submitted("Gender"), student.gender(), "Gender");
        softly.assertEquals(submitted("Mobile"), student.mobile(), "Mobile");
        softly.assertEquals(submitted("Address"), student.address(), "Address");
        softly.assertAll();
    }

    /** Writes PASS or FAIL into the result column of this student's row. */
    @AfterMethod(alwaysRun = true)
    public void recordResult(ITestResult result) throws IOException {
        if (result.getParameters().length == 1 && result.getParameters()[0] instanceof StudentRecord student) {
            String outcome = result.isSuccess() ? "PASS" : "FAIL";
            resultsWorkbook.setCellValue(student.rowNumber(), "result", outcome, resultsFile.toString());
            LOG.info("{} -> {} (saved to {})", student, outcome, resultsFile);
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() throws IOException {
        if (driver != null) {
            driver.quit();
        }
        if (resultsWorkbook != null) {
            resultsWorkbook.close();
        }
        if (formServer != null) {
            formServer.close();
        }
    }

    /** The page to open. The live test overrides this with the demoqa.com address. */
    protected String formUrl() {
        return formServer.url("student-registration.html");
    }

    /** Whether to start the local practice page. The live test returns false. */
    protected boolean usesLocalPage() {
        return true;
    }

    /** Name of the results workbook under target/test-results. */
    protected String resultsFileName() {
        return "student-data-results.xlsx";
    }

    /** Anything a page needs before typing. The local page needs nothing. */
    protected void prepareForm() {
        // nothing to do on the local practice page
    }

    /**
     * Clicks the label of the gender radio button, the way a person would.
     * (On demoqa the round button itself is hidden behind its label, which is why the original
     * used a JavaScript click. Clicking the label works on both pages and stays user-like.)
     */
    private void selectGender(String gender) {
        int option = switch (gender.trim().toLowerCase()) {
            case "male" -> 1;
            case "female" -> 2;
            case "other" -> 3;
            default -> throw new IllegalArgumentException("Unknown gender '" + gender + "' in the test data");
        };
        click(driver.findElement(By.cssSelector("label[for='gender-radio-" + option + "']")));
    }

    /**
     * A normal click, with a JavaScript click as a fallback when something (an advert, a sticky
     * footer) covers the element. Prefer the normal click: it fails when a real user could not
     * click either, which is often a real bug.
     */
    protected void click(WebElement element) {
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        jsExecutor.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        try {
            element.click();
        } catch (ElementClickInterceptedException covered) {
            LOG.warn("Click on {} was blocked by another element; using a JavaScript click", element);
            jsExecutor.executeScript("arguments[0].click();", element);
        }
    }

    /** The value next to a label in the "Thanks" dialog's table. */
    private String submitted(String label) {
        return driver.findElement(By.xpath(
                "//div[@role='dialog']//td[normalize-space()='" + label + "']/following-sibling::td"))
                .getText().trim();
    }

    protected WebDriver driver() {
        return driver;
    }
}
