package io.github.logeshlodi.apachepoi.lesson03_celltypes;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.annotations.Test;

/**
 * Lesson 3: every cell has a type, and each type is read differently.
 *
 * <p>The Scores sheet holds text, numbers, true/false, dates, formulas, a blank and an error.
 */
public class CellTypesTest {

    static final Path LESSON_DATA = Path.of("src/test/resources/test-data/lesson-data.xlsx");

    /** A switch over CellType: the standard way to read a cell whose type you do not know. */
    static String describe(Cell cell, FormulaEvaluator evaluator) {
        CellType type = cell.getCellType() == CellType.FORMULA
                ? evaluator.evaluateFormulaCell(cell)   // the type of the formula's RESULT
                : cell.getCellType();
        return switch (type) {
            case STRING -> "text: " + cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? "date: " + cell.getLocalDateTimeCellValue().toLocalDate()  // dates are numbers with a date format
                    : "number: " + cell.getNumericCellValue();
            case BOOLEAN -> "boolean: " + cell.getBooleanCellValue();
            case ERROR -> "error: " + FormulaError.forInt(cell.getErrorCellValue()).getString();
            case BLANK -> "blank";
            default -> "other: " + type;
        };
    }

    @Test
    public void readsEachTypeWithItsOwnGetter() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            Row asha = workbook.getSheet("Scores").getRow(1);

            assertEquals(describe(asha.getCell(0), evaluator), "text: Asha");
            assertEquals(describe(asha.getCell(1), evaluator), "number: 82.0");
            assertEquals(describe(asha.getCell(2), evaluator), "boolean: true");
            assertEquals(describe(asha.getCell(3), evaluator), "date: 2026-03-14");
            assertEquals(describe(asha.getCell(4), evaluator), "text: A");   // =IF(B2>=75,"A",...)
        }
    }

    @Test
    public void datesAreNumbersWithADateFormat() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            Cell examDate = workbook.getSheet("Scores").getRow(1).getCell(3);

            assertEquals(examDate.getCellType(), CellType.NUMERIC);       // no separate DATE type
            assertTrue(DateUtil.isCellDateFormatted(examDate));
            assertEquals(examDate.getLocalDateTimeCellValue().toLocalDate(), LocalDate.of(2026, 3, 14));
            assertEquals(new DataFormatter().formatCellValue(examDate), "2026-03-14"); // as Excel shows it
        }
    }

    @Test
    public void formulasHaveACachedResultAndCanBeRecalculated() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            Sheet scores = workbook.getSheet("Scores");
            Cell average = scores.getRow(5).getCell(1);                    // =AVERAGE(B2:B4)
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            assertEquals(average.getCellFormula(), "AVERAGE(B2:B4)");       // the formula text
            assertEquals(average.getCachedFormulaResultType(), CellType.NUMERIC);
            assertEquals(average.getNumericCellValue(), 62.333, 0.001);     // value saved in the file
            assertEquals(evaluator.evaluate(average).getNumberValue(), 62.333, 0.001); // calculated now
            assertEquals(new DataFormatter().formatCellValue(average, evaluator), "62.33333333");
        }
    }

    @Test
    public void errorsAndBlanksAreTypesToo() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            Sheet scores = workbook.getSheet("Scores");

            assertEquals(describe(scores.getRow(6).getCell(1), evaluator), "error: #DIV/0!"); // =1/0
            Cell blank = scores.getRow(5).getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            assertEquals(describe(blank, evaluator), "blank");
            assertFalse(scores.getRow(3).getCell(2).getBooleanCellValue(), "Sam did not pass");
        }
    }
}
