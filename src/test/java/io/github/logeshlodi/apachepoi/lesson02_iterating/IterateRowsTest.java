package io.github.logeshlodi.apachepoi.lesson02_iterating;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Row.MissingCellPolicy;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.annotations.Test;

/**
 * Lesson 2: loop over rows and cells, and the counting traps that come with it.
 */
public class IterateRowsTest {

    static final Path LESSON_DATA = Path.of("src/test/resources/test-data/lesson-data.xlsx");
    private final DataFormatter formatter = new DataFormatter();

    @Test
    public void rowCountsAreIndexesNotSizes() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            Sheet calculator = workbook.getSheet("Calculator"); // header + 6 cases

            // getLastRowNum() is the INDEX of the last row: 6, not 7.
            assertEquals(calculator.getLastRowNum(), 6);
            // getPhysicalNumberOfRows() counts rows that exist: 7 (header included).
            assertEquals(calculator.getPhysicalNumberOfRows(), 7);
            // getLastCellNum() is one PAST the last cell: 5 for columns A to E.
            assertEquals(calculator.getRow(0).getLastCellNum(), 5);
        }
    }

    @Test
    public void forEachLoopsOverRowsAndCells() throws IOException {
        List<String> operations = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            for (Row row : workbook.getSheet("Calculator")) {   // Sheet is Iterable<Row>
                if (row.getRowNum() == 0) {
                    continue;                                     // skip the header
                }
                operations.add(formatter.formatCellValue(row.getCell(2)));
            }
        }
        assertEquals(operations, List.of("add", "subtract", "multiply", "divide", "divide", "add"));
    }

    @Test
    public void theCellIteratorSkipsEmptyCells() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            Row vikram = workbook.getSheet("Scores").getRow(2); // no remark in column F

            int cellsSeen = 0;
            for (Cell ignored : vikram) {                       // Row is Iterable<Cell>
                cellsSeen++;
            }
            // Only the 5 cells that exist. Reading "column 5" with a for-each loop would silently
            // read nothing, which is why position-based loops use an index instead.
            assertEquals(cellsSeen, 5);
            assertEquals(vikram.getLastCellNum(), 5);
        }
    }

    @Test
    public void missingCellPolicyDecidesWhatAnEmptyCellReturns() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(LESSON_DATA.toFile(), null, true)) {
            Row vikram = workbook.getSheet("Scores").getRow(2);

            // Default policy: a cell that does not exist is null (NullPointerException risk).
            assertNull(vikram.getCell(5));
            // CREATE_NULL_AS_BLANK gives a blank cell to read safely.
            assertEquals(formatter.formatCellValue(vikram.getCell(5, MissingCellPolicy.CREATE_NULL_AS_BLANK)), "");
        }
    }
}
