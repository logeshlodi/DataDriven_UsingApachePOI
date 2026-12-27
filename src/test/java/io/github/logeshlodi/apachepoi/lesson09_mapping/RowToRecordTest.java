package io.github.logeshlodi.apachepoi.lesson09_mapping;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * Lesson 9: turn rows into typed Java objects, and check the data before trusting it.
 *
 * <p>Tests that pass {@code Map<String, String>} or {@code getCellData(i, 3)} around stay full of
 * parsing and magic numbers. One small mapping step at the edge gives the rest of the code real
 * types ({@code int}, {@code boolean}, {@code LocalDate}) and fails early, with the row number,
 * when the sheet is wrong.
 */
public class RowToRecordTest {

    static final String LESSON_DATA = "src/test/resources/test-data/lesson-data.xlsx";

    /** One row of the Scores sheet. The compact constructor rejects bad data. */
    record ExamResult(String name, int score, boolean passed, LocalDate examDate, String grade) {
        ExamResult {
            if (name.isBlank()) {
                throw new IllegalArgumentException("name is empty");
            }
            if (score < 0 || score > 100) {
                throw new IllegalArgumentException("score must be 0-100, was " + score);
            }
        }

        static ExamResult fromRow(Map<String, String> row) {
            return new ExamResult(
                    row.get("name"),
                    Integer.parseInt(row.get("score")),
                    Boolean.parseBoolean(row.get("passed")),     // DataFormatter gives "TRUE"/"FALSE"
                    LocalDate.parse(row.get("examDate")),          // the sheet's yyyy-mm-dd format
                    row.get("grade"));
        }
    }

    @Test
    public void mapsEveryStudentRowToARecord() throws IOException {
        List<ExamResult> results = readStudents();

        assertEquals(results.size(), 3);
        ExamResult asha = results.get(0);
        assertEquals(asha.score(), 82);
        assertTrue(asha.passed());
        assertEquals(asha.examDate(), LocalDate.of(2026, 3, 14));
        assertEquals(asha.grade(), "A");
        assertEquals(results.stream().filter(ExamResult::passed).count(), 2);
    }

    @Test
    public void badDataFailsEarlyWithAClearMessage() {
        Map<String, String> typo = Map.of("name", "Asha", "score", "820", "passed", "TRUE",
                "examDate", "2026-03-14", "grade", "A");
        IllegalArgumentException error = org.testng.Assert.expectThrows(
                IllegalArgumentException.class, () -> ExamResult.fromRow(typo));
        assertEquals(error.getMessage(), "score must be 0-100, was 820");

        Map<String, String> notANumber = Map.of("name", "Asha", "score", "eighty", "passed", "TRUE",
                "examDate", "2026-03-14", "grade", "A");
        assertThrows(NumberFormatException.class, () -> ExamResult.fromRow(notANumber));
    }

    /** The student rows are the ones with a date; the summary rows below them are left out. */
    private static List<ExamResult> readStudents() throws IOException {
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(LESSON_DATA, "Scores");
            return excel.readAllRows().stream()
                    .filter(row -> !row.get("examDate").isEmpty())
                    .map(ExamResult::fromRow)
                    .toList();
        }
    }
}
