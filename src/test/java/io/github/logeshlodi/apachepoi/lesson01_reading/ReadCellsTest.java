package io.github.logeshlodi.apachepoi.lesson01_reading;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.Test;

/**
 * Lesson 1: open a workbook and read one cell.
 *
 * <p>The object model is Workbook > Sheet > Row > Cell, and every index starts at 0:
 * cell A1 is row 0, column 0; cell C2 is row 1, column 2.
 */
public class ReadCellsTest {

    static final Path TEST_DATA = Path.of("src/test/resources/test-data/student-data.xlsx");

    @Test
    public void openAnXlsxFileAndReadACell() throws IOException {
        // XSSFWorkbook is the .xlsx class. try-with-resources closes the file even if a check fails.
        try (InputStream inputStream = Files.newInputStream(TEST_DATA);
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheet("STUDENT_DATA");   // by name (safer than by position)
            Row firstDataRow = sheet.getRow(1);                  // Excel row 2
            Cell firstName = firstDataRow.getCell(0);            // column A

            assertEquals(firstName.getStringCellValue(), "Asha");
            assertEquals(workbook.getSheetAt(0).getSheetName(), "STUDENT_DATA"); // by position
        }
    }

    @Test
    public void workbookFactoryOpensAnyExcelFormat() throws IOException {
        // WorkbookFactory looks at the file's content, not its name, and returns XSSF or HSSF.
        // Code written against the Workbook interface then works for .xlsx and .xls alike.
        try (Workbook workbook = WorkbookFactory.create(TEST_DATA.toFile(), null, true)) { // true = read-only
            assertEquals(workbook.getClass().getSimpleName(), "XSSFWorkbook");
            assertEquals(workbook.getNumberOfSheets(), 1);
        }
    }

    @Test
    public void numbersNeedDataFormatterNotGetStringCellValue() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(TEST_DATA.toFile(), null, true)) {
            Cell mobile = workbook.getSheet("STUDENT_DATA").getRow(1).getCell(3);

            // The mobile number is stored as a number. Asking for a string fails ...
            assertThrows(IllegalStateException.class, mobile::getStringCellValue);
            // ... and the raw double is not what the user typed.
            assertEquals(mobile.getNumericCellValue(), 9.876500001E9);
            // DataFormatter returns the text Excel shows. This is why ExcelUtils uses it.
            assertEquals(new DataFormatter().formatCellValue(mobile), "9876500001");
        }
    }

    @Test
    public void missingSheetsRowsAndCellsAreNull() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(TEST_DATA.toFile(), null, true)) {
            assertNull(workbook.getSheet("NoSuchSheet"), "getSheet returns null, it does not throw");
            Sheet sheet = workbook.getSheet("STUDENT_DATA");
            assertNull(sheet.getRow(100), "a row nobody typed in does not exist");
            assertNotNull(sheet.getRow(1));
            assertNull(sheet.getRow(1).getCell(6), "the empty result cell does not exist either");
        }
    }
}
