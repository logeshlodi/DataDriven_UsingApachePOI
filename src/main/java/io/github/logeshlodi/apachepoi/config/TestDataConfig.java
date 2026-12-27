package io.github.logeshlodi.apachepoi.config;

import java.nio.file.Path;

/**
 * Values shared by the tests: where the test data lives and which page the form test opens.
 *
 * <p>The original used {@code "src\\testData\\"}, a Windows-only path relative to the Eclipse
 * project folder. {@link Path} builds the right separator on Windows, macOS and Linux, and the
 * paths below are relative to the repository root, which is where Maven and the IDEs run tests.
 *
 * <p>Every value can be changed without editing code, with a JVM system property, for example
 * {@code ./mvnw verify -Dtestdata.file=path/to/MyData.xlsx}.
 */
public final class TestDataConfig {

    /** The student registration form on demoqa.com, the site the original example used. */
    public static final String URL = "https://demoqa.com/automation-practice-form";

    /** Folder of the test data (Maven's standard place for test files). */
    public static final String PATH_TEST_DATA = "src/test/resources/test-data";
    /** The workbook the form test reads. */
    public static final String FILE_TEST_DATA = "student-data.xlsx";
    /** The sheet in that workbook with one student per row. */
    public static final String SHEET_STUDENT_DATA = "STUDENT_DATA";

    /** Where test runs write their copy of the workbook with a result column filled in. */
    public static final String PATH_RESULTS = "target/test-results";

    private TestDataConfig() {
        // Only constants: no instances.
    }

    /** The test data workbook, or the file named by {@code -Dtestdata.file}. */
    public static Path testDataFile() {
        return Path.of(System.getProperty("testdata.file", PATH_TEST_DATA + "/" + FILE_TEST_DATA));
    }

    /** The results workbook for a run, for example {@code target/test-results/student-data-results.xlsx}. */
    public static Path resultsFile() {
        return resultsFile("student-data-results.xlsx");
    }

    /** A named results workbook under {@code target/test-results}. */
    public static Path resultsFile(String fileName) {
        return Path.of(System.getProperty("results.dir", PATH_RESULTS), fileName);
    }

    /** The form URL, or the one named by {@code -Dform.url}. */
    public static String formUrl() {
        return System.getProperty("form.url", URL);
    }
}
