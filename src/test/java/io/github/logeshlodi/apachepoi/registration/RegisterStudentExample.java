package io.github.logeshlodi.apachepoi.registration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.apachepoi.browser.DriverFactory;
import io.github.logeshlodi.apachepoi.browser.PracticeFormServer;
import io.github.logeshlodi.apachepoi.config.TestDataConfig;
import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * The original way to run this example: a plain Java program with a {@code main} method, no test
 * framework. It opens the student registration form, then for every row of the STUDENT_DATA sheet
 * reads the cells by column number, fills in the form, clicks the gender radio button with
 * JavaScript, scrolls to the bottom, submits, and writes PASS or FAIL into column G of the sheet.
 *
 * <p>Restored from the old version ({@code DataDriven_UsingApachePOI/src/testCases/RegisterStudentTest.java},
 * which was a {@code main} program). {@link RegisterStudentTest} is the TestNG version of the same
 * flow; compare the two to see what a test framework adds (one report line per row, a data
 * provider, setup and teardown). Small fixes so it runs anywhere: the page is opened again for
 * every row (the old loop found the fields once, so a second row failed), the results go to a copy
 * under {@code target/test-results} instead of the committed workbook, and the ad-blocker extension
 * file the old version loaded is gone.
 *
 * <p>Run it from the IDE (right-click, Run As Java Application), or with Maven:
 * <pre>
 * ./mvnw test -Dtest=RegisterStudentExampleTest      (CI runs it this way)
 * </pre>
 * By default it opens the local copy of the form. {@code -Dpractice.site=live} opens demoqa.com,
 * where adverts can cover the Submit button; {@link RegisterStudentLiveTest} shows how to handle them.
 */
public class RegisterStudentExample {

	static final String RESULTS_FILE_NAME = "student-data-main-results.xlsx";

	public static void main(String[] args) throws IOException {
		Path resultsFile = TestDataConfig.resultsFile(RESULTS_FILE_NAME);
		if ("live".equalsIgnoreCase(System.getProperty("practice.site", "local"))) {
			run(TestDataConfig.formUrl(), resultsFile);
		} else {
			try (PracticeFormServer formServer = PracticeFormServer.start()) {
				run(formServer.url("student-registration.html"), resultsFile);
			}
		}
		System.out.println("Results saved to " + resultsFile.toAbsolutePath());
	}

	/** Fills in the form once per Excel row and returns the PASS/FAIL written for each row. */
	public static List<String> run(String formUrl, Path resultsFile) throws IOException {
		// Work on a copy, so the committed test data never changes.
		Files.createDirectories(resultsFile.toAbsolutePath().getParent());
		Files.copy(TestDataConfig.testDataFile(), resultsFile, StandardCopyOption.REPLACE_EXISTING);
		String excelFilePath = resultsFile.toString();

		List<String> results = new ArrayList<>();
		WebDriver driver = DriverFactory.create();
		try (ExcelUtils excelUtils = new ExcelUtils()) {
			// initialise the workbook and the sheet
			excelUtils.setExcelFile(excelFilePath, TestDataConfig.SHEET_STUDENT_DATA);

			// row 0 is the header row, so the data starts at row 1
			for (int i = 1; i <= excelUtils.getRowCountInSheet(); i++) {
				driver.get(formUrl);

				// Identify the WebElements for the student registration form
				WebElement firstName = driver.findElement(By.id("firstName"));
				WebElement lastName = driver.findElement(By.id("lastName"));
				WebElement email = driver.findElement(By.id("userEmail"));
				WebElement mobile = driver.findElement(By.id("userNumber"));
				WebElement address = driver.findElement(By.id("currentAddress"));
				WebElement submitButton = driver.findElement(By.id("submit"));

				// Enter the values read from Excel: columns A to E
				firstName.sendKeys(excelUtils.getCellData(i, 0));
				lastName.sendKeys(excelUtils.getCellData(i, 1));
				email.sendKeys(excelUtils.getCellData(i, 2));
				mobile.sendKeys(excelUtils.getCellData(i, 3));
				address.sendKeys(excelUtils.getCellData(i, 4));

				// Click the gender radio button (column F) using JavaScript
				JavascriptExecutor js = (JavascriptExecutor) driver;
				WebElement gender = driver.findElement(By.id("gender-radio-" + genderOption(excelUtils.getCellData(i, 5))));
				js.executeScript("arguments[0].click();", gender);

				// Scroll to the bottom of the page, then submit
				js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
				submitButton.click();

				// Verify the confirmation message and write PASS or FAIL in column G
				String result = confirmationShown(driver) ? "PASS" : "FAIL";
				excelUtils.setCellValue(i, 6, result, excelFilePath);
				System.out.println("Row " + i + ": " + result);
				results.add(result);
			}
		} finally {
			// closing the driver
			driver.quit();
		}
		return results;
	}

	private static boolean confirmationShown(WebDriver driver) {
		try {
			WebElement confirmationMessage = new WebDriverWait(driver, Duration.ofSeconds(10))
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
			return confirmationMessage.getText().trim().equals("Thanks for submitting the form");
		} catch (TimeoutException notShown) {
			return false;
		}
	}

	private static int genderOption(String gender) {
		return switch (gender.trim().toLowerCase()) {
			case "female" -> 2;
			case "other" -> 3;
			default -> 1; // Male, the value the old version always chose
		};
	}
}
