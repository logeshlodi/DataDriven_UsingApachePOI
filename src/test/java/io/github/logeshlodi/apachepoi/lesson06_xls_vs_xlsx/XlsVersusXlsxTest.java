package io.github.logeshlodi.apachepoi.lesson06_xls_vs_xlsx;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Lesson 6: the two Excel formats and their POI classes.
 *
 * <table>
 *   <caption>Formats</caption>
 *   <tr><th>File</th><th>Since</th><th>POI classes</th><th>Max rows x columns</th></tr>
 *   <tr><td>.xls</td><td>Excel 97</td><td>HSSF (HSSFWorkbook...)</td><td>65,536 x 256</td></tr>
 *   <tr><td>.xlsx</td><td>Excel 2007</td><td>XSSF (XSSFWorkbook...)</td><td>1,048,576 x 16,384</td></tr>
 * </table>
 *
 * <p>Code that uses the interfaces in {@code org.apache.poi.ss.usermodel} (Workbook, Sheet,
 * Row, Cell) works with both. Only the line that creates the workbook needs to know the format.
 */
public class XlsVersusXlsxTest {

    @DataProvider
    public static Object[][] formats() {
        return new Object[][] {
            {"xls", SpreadsheetVersion.EXCEL97, 65_536},
            {"xlsx", SpreadsheetVersion.EXCEL2007, 1_048_576},
        };
    }

    @Test(dataProvider = "formats")
    public void sameCodeWorksForBothFormats(String extension, SpreadsheetVersion version, int maxRows) throws IOException {
        Path file = Path.of("target/lesson-output/lesson06." + extension);
        Files.createDirectories(file.getParent());

        try (Workbook workbook = extension.equals("xls") ? new HSSFWorkbook() : new XSSFWorkbook()) {
            assertEquals(workbook.getSpreadsheetVersion(), version);
            assertEquals(workbook.getSpreadsheetVersion().getMaxRows(), maxRows);
            writeGreeting(workbook);                   // format-independent code
            try (OutputStream outputStream = Files.newOutputStream(file)) {
                workbook.write(outputStream);
            }
        }

        try (Workbook reread = WorkbookFactory.create(file.toFile(), null, true)) {
            assertEquals(reread.getSheet("Hello").getRow(0).getCell(0).getStringCellValue(), "Hello, " + extension);
        }
    }

    @Test
    public void xlsCannotGoPastRow65536() throws IOException {
        try (Workbook workbook = new HSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Too big");
            sheet.createRow(65_535); // the last allowed row (0-based)
            assertThrows(IllegalArgumentException.class, () -> sheet.createRow(65_536));
        }
    }

    private static void writeGreeting(Workbook workbook) {
        String kind = workbook instanceof HSSFWorkbook ? "xls" : "xlsx";
        workbook.createSheet("Hello").createRow(0).createCell(0).setCellValue("Hello, " + kind);
    }
}
