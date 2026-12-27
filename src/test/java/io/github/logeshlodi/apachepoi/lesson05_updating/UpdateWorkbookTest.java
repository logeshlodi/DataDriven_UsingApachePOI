package io.github.logeshlodi.apachepoi.lesson05_updating;

import static org.testng.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.annotations.Test;

/**
 * Lesson 5: change an existing workbook safely.
 *
 * <p>Three rules: work on a copy, read the file completely before writing it back, and tell
 * Excel to recalculate formulas whose inputs changed.
 */
public class UpdateWorkbookTest {

    static final Path SOURCE = Path.of("src/test/resources/test-data/lesson-data.xlsx");
    static final Path COPY = Path.of("target/lesson-output/lesson05-updated.xlsx");

    @Test
    public void updateACopyAndRecalculateFormulas() throws IOException {
        // 1. Work on a copy, so a test run never changes the committed data.
        Files.createDirectories(COPY.getParent());
        Files.copy(SOURCE, COPY, StandardCopyOption.REPLACE_EXISTING);

        // 2. Read everything into memory and CLOSE the input before writing to the same path.
        //    Writing while the input stream is still open corrupts the file on some systems.
        Workbook workbook;
        try (InputStream inputStream = Files.newInputStream(COPY)) {
            workbook = WorkbookFactory.create(inputStream);
        }

        try (workbook) {
            Sheet scores = workbook.getSheet("Scores");
            scores.getRow(3).getCell(1).setCellValue(91);           // Sam's score: 41 -> 91

            Row added = scores.createRow(scores.getLastRowNum() + 1); // a new row at the end
            added.createCell(0).setCellValue("Added by lesson 5");

            // 3. The cached result of =AVERAGE(B2:B4) is now stale. Either evaluate it here,
            //    or set this flag so Excel recalculates when it opens the file.
            workbook.setForceFormulaRecalculation(true);
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();

            try (OutputStream outputStream = Files.newOutputStream(COPY)) {
                workbook.write(outputStream);
            }
        }

        try (Workbook reread = WorkbookFactory.create(COPY.toFile(), null, true)) {
            Sheet scores = reread.getSheet("Scores");
            DataFormatter formatter = new DataFormatter();
            assertEquals(formatter.formatCellValue(scores.getRow(3).getCell(1)), "91");
            assertEquals(scores.getRow(5).getCell(1).getNumericCellValue(), 79.0, 0.001); // (82+64+91)/3
            assertEquals(scores.getRow(3).getCell(4).getStringCellValue(), "A", "Sam's grade formula updated too");
            assertEquals(formatter.formatCellValue(scores.getRow(scores.getLastRowNum()).getCell(0)), "Added by lesson 5");
        }
        try (Workbook original = WorkbookFactory.create(SOURCE.toFile(), null, true)) {
            assertEquals(original.getSheet("Scores").getRow(3).getCell(1).getNumericCellValue(), 41.0);
        }
    }
}
