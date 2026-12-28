package io.github.logeshlodi.apachepoi.registration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.browser.PracticeFormServer;
import io.github.logeshlodi.apachepoi.config.TestDataConfig;
import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * Runs the plain {@code main}-program version of the form example ({@link RegisterStudentExample})
 * on the local practice page, so CI checks that the original way to run it still works, and
 * reads the results workbook back to check every row was written as PASS.
 */
@Test(groups = "browser")
public class RegisterStudentExampleTest {

	@Test
	public void mainProgramWritesPassForEveryRow() throws IOException {
		Path resultsFile = TestDataConfig.resultsFile(RegisterStudentExample.RESULTS_FILE_NAME);
		List<String> results;
		try (PracticeFormServer formServer = PracticeFormServer.start()) {
			results = RegisterStudentExample.run(formServer.url("student-registration.html"), resultsFile);
		}

		assertFalse(results.isEmpty(), "the sheet has student rows");
		try (ExcelUtils excel = new ExcelUtils()) {
			excel.setExcelFile(resultsFile.toString(), TestDataConfig.SHEET_STUDENT_DATA);
			for (int row = 1; row <= results.size(); row++) {
				assertEquals(results.get(row - 1), "PASS", "result returned for row " + row);
				assertEquals(excel.getCellData(row, "result"), "PASS", "result written to row " + row);
			}
		}
	}
}
