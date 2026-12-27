package io.github.logeshlodi.apachepoi.lesson04_writing;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.Test;

/**
 * Lesson 4: create a new workbook, style it and save it. A typical use is a test report or an
 * input file for another system.
 */
public class CreateWorkbookTest {

    static final Path OUTPUT = Path.of("target/lesson-output/lesson04-report.xlsx");

    @Test
    public void createStyleAndSaveAWorkbook() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Run report");

            // Styles belong to the workbook and are shared by cells. Create each style ONCE:
            // a workbook can hold about 64,000 styles, and a new style per cell runs out fast.
            CellStyle header = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            header.setFont(bold);
            header.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setBorderBottom(BorderStyle.THIN);

            CellStyle date = workbook.createCellStyle();
            date.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("dd-mmm-yyyy"));

            CellStyle percent = workbook.createCellStyle();
            percent.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("0.0%"));

            // A title merged across three columns
            Row title = sheet.createRow(0);
            title.createCell(0).setCellValue("Nightly run");
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

            Row columns = sheet.createRow(1);
            String[] names = {"Run date", "Tests", "Pass rate"};
            for (int c = 0; c < names.length; c++) {
                Cell cell = columns.createCell(c);
                cell.setCellValue(names[c]);
                cell.setCellStyle(header);
            }

            Row data = sheet.createRow(2);
            Cell runDate = data.createCell(0);
            runDate.setCellValue(LocalDate.of(2026, 12, 23));
            runDate.setCellStyle(date);
            data.createCell(1).setCellValue(120);
            Cell passRate = data.createCell(2);
            passRate.setCellValue(0.975);
            passRate.setCellStyle(percent);

            sheet.createFreezePane(0, 2);          // headers stay visible when scrolling
            for (int c = 0; c < names.length; c++) {
                sheet.setColumnWidth(c, 14 * 256); // width is in 1/256 of a character
            }
            // sheet.autoSizeColumn(c) also works, but it measures text with the JVM's fonts:
            // slow on big sheets and different on servers with no fonts installed.

            Files.createDirectories(OUTPUT.getParent());
            try (OutputStream outputStream = Files.newOutputStream(OUTPUT)) {
                workbook.write(outputStream);
            }
        }

        // Read the file back: the best check that what was written is what Excel will show.
        try (Workbook reread = WorkbookFactory.create(OUTPUT.toFile(), null, true)) {
            Sheet sheet = reread.getSheet("Run report");
            DataFormatter formatter = new DataFormatter();
            assertEquals(formatter.formatCellValue(sheet.getRow(2).getCell(0)), "23-Dec-2026");
            assertEquals(formatter.formatCellValue(sheet.getRow(2).getCell(2)), "97.5%");
            assertTrue(reread.getFontAt(sheet.getRow(1).getCell(0).getCellStyle().getFontIndex()).getBold());
            assertEquals(sheet.getMergedRegion(0).formatAsString(), "A1:C1");
        }
    }
}
