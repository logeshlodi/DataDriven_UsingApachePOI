package io.github.logeshlodi.apachepoi.excel;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.config.TestDataConfig;

/**
 * Checks {@link ExcelUtils} without a browser, on small workbooks this test builds itself.
 * These run on every build, on Windows and Linux, in a few seconds.
 */
public class ExcelUtilsTest {

    private Path tempFolder;
    private Path xlsxFile;
    private Path xlsFile;

    @BeforeClass
    public void createWorkbooks() throws IOException {
        tempFolder = Files.createTempDirectory("excel-utils-test");
        xlsxFile = tempFolder.resolve("People.xlsx");
        xlsFile = tempFolder.resolve("People.xls");
        try (Workbook workbook = new XSSFWorkbook()) {
            fill(workbook);
            save(workbook, xlsxFile);
        }
        try (Workbook workbook = new HSSFWorkbook()) {
            fill(workbook);
            save(workbook, xlsFile);
        }
    }

    @AfterClass(alwaysRun = true)
    public void deleteWorkbooks() throws IOException {
        try (var files = Files.walk(tempFolder)) {
            files.sorted(java.util.Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        }
    }

    @Test
    public void readsTextNumbersAndFormulasAsExcelShowsThem() throws IOException {
        try (ExcelUtils excel = open(xlsxFile)) {
            assertEquals(excel.getCellData(1, 0), "Asha");
            // A number cell read with getStringCellValue() throws; DataFormatter gives the text.
            assertEquals(excel.getCellData(1, 2), "9876500001");
            // The formula =B2*2 is calculated, not returned as "B2*2".
            assertEquals(excel.getCellData(1, 3), "60");
        }
    }

    @Test
    public void findsColumnsByHeaderName() throws IOException {
        try (ExcelUtils excel = open(xlsxFile)) {
            assertEquals(excel.getColumnIndex("mobile"), 2);
            assertEquals(excel.getColumnIndex(" NAME "), 0, "case and outer spaces are ignored");
            assertEquals(excel.getCellData(2, "name"), "Vikram");
            assertThrows(IllegalArgumentException.class, () -> excel.getColumnIndex("salary"));
        }
    }

    @Test
    public void missingRowsAndCellsAreEmptyNotNull() throws IOException {
        try (ExcelUtils excel = open(xlsxFile)) {
            assertEquals(excel.getCellData(2, 3), "", "empty cell");
            assertEquals(excel.getCellData(99, 0), "", "row that does not exist");
        }
    }

    @Test
    public void countsDataRowsAndSkipsBlankOnes() throws IOException {
        try (ExcelUtils excel = open(xlsxFile)) {
            // header + 2 people + 1 blank formatted row + 1 person
            assertEquals(excel.getRowCountInSheet(), 4);
            List<Map<String, String>> rows = excel.readAllRows();
            assertEquals(rows.size(), 3);
            assertEquals(rows.get(2).get("name"), "Sam");
            assertEquals(excel.getHeaders(), List.of("name", "age", "mobile", "double age"));
        }
    }

    @Test
    public void opensOldXlsFilesToo() throws IOException {
        try (ExcelUtils excel = open(xlsFile)) {
            assertEquals(excel.getCellData(1, "name"), "Asha");
            assertEquals(excel.getCellData(1, "double age"), "60");
        }
    }

    @Test
    public void writesValuesAndCreatesMissingRowsAndCells() throws IOException {
        Path resultsCopy = tempFolder.resolve("out/People-results.xlsx");
        try (ExcelUtils excel = open(xlsxFile)) {
            excel.setCellValue(1, "age", "31", resultsCopy.toString());
            excel.setCellValue(10, 5, "new row", resultsCopy.toString());
        }
        try (ExcelUtils reread = open(resultsCopy)) {
            assertEquals(reread.getCellData(1, 1), "31");
            assertEquals(reread.getCellData(10, 5), "new row");
        }
        try (ExcelUtils original = open(xlsxFile)) {
            assertEquals(original.getCellData(1, 1), "30", "the source workbook is unchanged");
        }
    }

    @Test
    public void reportsAWrongSheetNameClearly() {
        IllegalArgumentException error = expectThrows(IllegalArgumentException.class,
                () -> new ExcelUtils().setExcelFile(xlsxFile.toString(), "NoSuchSheet"));
        assertTrue(error.getMessage().contains("NoSuchSheet"), error.getMessage());
    }

    @Test
    public void refusesToReadBeforeAFileIsOpened() {
        assertThrows(IllegalStateException.class, () -> new ExcelUtils().getCellData(0, 0));
    }

    @Test
    public void committedTestDataHasTheColumnsTheFormTestNeeds() throws IOException {
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(TestDataConfig.testDataFile().toString(), TestDataConfig.SHEET_STUDENT_DATA);
            assertEquals(excel.getHeaders(),
                    List.of("firstName", "lastName", "email", "mobile", "address", "gender", "result"));
            assertEquals(excel.readAllRows().size(), 3);
            for (Map<String, String> row : excel.readAllRows()) {
                assertTrue(row.get("mobile").matches("\\d{10}"), "mobile must be 10 digits: " + row);
                assertTrue(row.get("email").endsWith("@example.com"),
                        "test data uses the reserved example.com domain, never real addresses: " + row);
                assertEquals(row.get("result"), "", "results are written to target/, never into the source file");
            }
        }
    }

    private static ExcelUtils open(Path file) throws IOException {
        ExcelUtils excel = new ExcelUtils();
        excel.setExcelFile(file.toString(), "People");
        return excel;
    }

    private static void fill(Workbook workbook) {
        Sheet sheet = workbook.createSheet("People");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("name");
        header.createCell(1).setCellValue("age");
        header.createCell(2).setCellValue("mobile");
        header.createCell(3).setCellValue("double age");

        Row asha = sheet.createRow(1);
        asha.createCell(0).setCellValue("Asha");
        asha.createCell(1).setCellValue(30);
        asha.createCell(2).setCellValue(9876500001d);
        asha.createCell(3).setCellFormula("B2*2");

        Row vikram = sheet.createRow(2);
        vikram.createCell(0).setCellValue("Vikram");
        vikram.createCell(1).setCellValue(41);

        // A row with formatting but no values, as Excel leaves behind after "Clear contents".
        sheet.createRow(3).createCell(0).setCellStyle(workbook.createCellStyle());

        sheet.createRow(4).createCell(0).setCellValue("Sam");
    }

    private static void save(Workbook workbook, Path file) throws IOException {
        try (OutputStream outputStream = Files.newOutputStream(file)) {
            workbook.write(outputStream);
        }
    }
}
