package io.github.logeshlodi.apachepoi.lesson07_streaming;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.testng.annotations.Test;

/**
 * Lesson 7: write a large sheet without running out of memory.
 *
 * <p>{@code XSSFWorkbook} keeps every cell in memory as XML objects; 100,000 rows can take
 * hundreds of megabytes. {@code SXSSFWorkbook} keeps only the last N rows (the "window") in
 * memory and writes older rows to a temporary file. The cost: rows that left the window cannot be
 * read or changed any more, and formulas are not evaluated.
 */
public class StreamingWriteTest {

    static final Path OUTPUT = Path.of("target/lesson-output/lesson07-large.xlsx");
    static final int ROWS = 100_000;

    @Test
    public void writeOneHundredThousandRowsWithAFixedWindow() throws IOException {
        Files.createDirectories(OUTPUT.getParent());

        // close() also deletes the temporary files (in POI 5 and later; older code called dispose()).
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) { // keep 100 rows in memory
            workbook.setCompressTempFiles(true);                  // smaller temp files on disk
            SXSSFSheet sheet = workbook.createSheet("Transactions");
            for (int r = 0; r < ROWS; r++) {
                Row row = sheet.createRow(r);
                row.createCell(0).setCellValue("TXN-" + r);
                row.createCell(1).setCellValue(r * 1.5);
            }
            // Row 0 has been flushed to disk and is no longer reachable from memory.
            assertNull(sheet.getRow(0));
            assertEquals(sheet.getRow(ROWS - 1).getCell(0).getStringCellValue(), "TXN-" + (ROWS - 1));

            try (OutputStream outputStream = Files.newOutputStream(OUTPUT)) {
                workbook.write(outputStream);
            }
        }

        // Reading a big file back with the normal API uses memory again; here it is only a check.
        try (Workbook reread = WorkbookFactory.create(OUTPUT.toFile(), null, true)) {
            Sheet sheet = reread.getSheet("Transactions");
            assertEquals(sheet.getLastRowNum(), ROWS - 1);
            assertEquals(sheet.getRow(0).getCell(0).getStringCellValue(), "TXN-0");
        }
    }
}
