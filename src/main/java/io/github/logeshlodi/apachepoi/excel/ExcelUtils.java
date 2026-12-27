package io.github.logeshlodi.apachepoi.excel;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads test data from an Excel sheet and writes results back to it.
 *
 * <p>The method names are the ones the original version used ({@code setExcelFile},
 * {@code getCellData}, {@code getRowCountInSheet}, {@code setCellValue}), so older notes still
 * match. What changed, and why:
 * <ul>
 *   <li>Each object holds its own workbook. The old fields were {@code static}, so two tests
 *       running at the same time would read each other's sheet.</li>
 *   <li>{@link WorkbookFactory} opens both {@code .xlsx} (XSSF) and old {@code .xls} (HSSF)
 *       files, so the code no longer depends on the file type.</li>
 *   <li>Files and streams are closed with try-with-resources. The old code never closed them,
 *       which keeps the file locked on Windows until the JVM exits.</li>
 *   <li>A missing row or cell returns an empty string instead of a {@code NullPointerException}.</li>
 *   <li>Columns can be looked up by their header name, so inserting a column in Excel does not
 *       silently shift every value.</li>
 * </ul>
 *
 * <p>Use it in a try-with-resources block:
 * <pre>{@code
 * try (ExcelUtils excel = new ExcelUtils()) {
 *     excel.setExcelFile(TestDataConfig.testDataFile().toString(), TestDataConfig.SHEET_STUDENT_DATA);
 *     String firstName = excel.getCellData(1, "firstName");
 * }
 * }</pre>
 */
public class ExcelUtils implements AutoCloseable {

    private static final Logger LOG = LogManager.getLogger(ExcelUtils.class);

    /** Turns any cell into the text a user sees in Excel: 1234567890, not 1.23456789E9. */
    private final DataFormatter formatter = new DataFormatter();

    private Workbook workbook;
    private Sheet sheet;
    private FormulaEvaluator evaluator;

    /**
     * Opens the workbook and selects a sheet.
     *
     * <p>The whole file is read into memory and the file is closed straight away, so the same
     * file can later be overwritten by {@link #setCellValue(int, int, String, String)}.
     *
     * @throws IllegalArgumentException if the workbook has no sheet with that name
     */
    public void setExcelFile(String excelFilePath, String sheetName) throws IOException {
        close(); // lets the same object be re-used for another file
        Path path = Path.of(excelFilePath);
        try (InputStream inputStream = Files.newInputStream(path)) {
            workbook = WorkbookFactory.create(inputStream);
        }
        sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            String missingSheetName = sheetName;
            close();
            throw new IllegalArgumentException("Sheet '" + missingSheetName + "' not found in " + path.toAbsolutePath());
        }
        evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        LOG.debug("Opened sheet {} of {}", sheetName, path);
    }

    /**
     * Returns a cell as the text Excel shows. Formulas are calculated first.
     *
     * @param rowNumber  0-based row index (row 0 is the header row)
     * @param cellNumber 0-based column index (column A is 0)
     * @return the cell text, or an empty string when the row or cell does not exist
     */
    public String getCellData(int rowNumber, int cellNumber) {
        Row row = requireSheet().getRow(rowNumber);
        if (row == null) {
            return "";
        }
        Cell cell = row.getCell(cellNumber);
        return cell == null ? "" : formatter.formatCellValue(cell, evaluator).trim();
    }

    /** Same as {@link #getCellData(int, int)}, but finds the column by its header text. */
    public String getCellData(int rowNumber, String columnName) {
        return getCellData(rowNumber, getColumnIndex(columnName));
    }

    /**
     * Number of rows below the header row.
     *
     * <p>{@code getLastRowNum()} is a 0-based index, so for a header plus three rows it returns 3,
     * which is exactly the number of data rows. A row that was cleared in Excel can still count if
     * it kept its formatting, so {@link #readAllRows()} skips rows that are completely blank.
     */
    public int getRowCountInSheet() {
        Sheet currentSheet = requireSheet();
        return currentSheet.getPhysicalNumberOfRows() == 0 ? 0 : currentSheet.getLastRowNum() - currentSheet.getFirstRowNum();
    }

    /**
     * Finds a column by the text in its header cell (row 0), ignoring case and outer spaces.
     *
     * @throws IllegalArgumentException if no header cell has that text
     */
    public int getColumnIndex(String columnName) {
        Row header = requireSheet().getRow(0);
        if (header != null) {
            for (Cell cell : header) {
                if (formatter.formatCellValue(cell).trim().equalsIgnoreCase(columnName.trim())) {
                    return cell.getColumnIndex();
                }
            }
        }
        throw new IllegalArgumentException("No column named '" + columnName + "' in sheet " + sheet.getSheetName());
    }

    /** The header texts, in column order. A gap in the header gives an empty string. */
    public List<String> getHeaders() {
        Row header = requireSheet().getRow(0);
        List<String> headers = new ArrayList<>();
        if (header != null) {
            for (int c = 0; c < header.getLastCellNum(); c++) {
                headers.add(getCellData(0, c));
            }
        }
        return headers;
    }

    /**
     * One data row as {@code header -> value}, for example {@code firstName -> Asha}.
     * A map keeps the test readable and survives columns being moved.
     */
    public Map<String, String> getRowData(int rowNumber) {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> headers = getHeaders();
        for (int c = 0; c < headers.size(); c++) {
            if (!headers.get(c).isEmpty()) {
                values.put(headers.get(c), getCellData(rowNumber, c));
            }
        }
        return values;
    }

    /** Every data row that is not completely blank, each as a {@code header -> value} map. */
    public List<Map<String, String>> readAllRows() {
        List<Map<String, String>> rows = new ArrayList<>();
        for (int r = 1; r <= getRowCountInSheet(); r++) {
            Map<String, String> row = getRowData(r);
            if (row.values().stream().anyMatch(value -> !value.isEmpty())) {
                rows.add(row);
            }
        }
        return rows;
    }

    /**
     * Writes a value into a cell and saves the workbook to {@code excelFilePath}.
     *
     * <p>The row and the cell are created when missing, and an existing cell keeps its formatting.
     * The old version always called {@code createCell}, which threw the cell's style away, and it
     * failed with a {@code NullPointerException} on a row that did not exist yet.
     *
     * <p>Save results to a copy (see {@link io.github.logeshlodi.apachepoi.config.TestDataConfig#resultsFile()}), not to the test data in
     * {@code src/test/resources}, so a test run never changes a file that is in Git.
     */
    public void setCellValue(int rowNum, int cellNum, String cellValue, String excelFilePath) throws IOException {
        Sheet currentSheet = requireSheet();
        Row row = currentSheet.getRow(rowNum) != null ? currentSheet.getRow(rowNum) : currentSheet.createRow(rowNum);
        Cell cell = row.getCell(cellNum) != null ? row.getCell(cellNum) : row.createCell(cellNum);
        cell.setCellValue(cellValue);
        save(excelFilePath);
    }

    /** Same as {@link #setCellValue(int, int, String, String)}, but finds the column by its header. */
    public void setCellValue(int rowNum, String columnName, String cellValue, String excelFilePath) throws IOException {
        setCellValue(rowNum, getColumnIndex(columnName), cellValue, excelFilePath);
    }

    /** Saves the workbook, creating missing parent folders. */
    public void save(String excelFilePath) throws IOException {
        Path path = Path.of(excelFilePath);
        if (path.toAbsolutePath().getParent() != null) {
            Files.createDirectories(path.toAbsolutePath().getParent());
        }
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            requireWorkbook().write(outputStream);
        }
        LOG.debug("Saved {}", path);
    }

    @Override
    public void close() throws IOException {
        if (workbook != null) {
            try {
                workbook.close();
            } finally {
                workbook = null;
                sheet = null;
                evaluator = null;
            }
        }
    }

    private Workbook requireWorkbook() {
        if (workbook == null) {
            throw new IllegalStateException("Call setExcelFile(path, sheetName) first");
        }
        return workbook;
    }

    private Sheet requireSheet() {
        requireWorkbook();
        return sheet;
    }
}
