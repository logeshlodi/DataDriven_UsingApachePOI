package io.github.logeshlodi.apachepoi.lesson08_dataprovider;

import static org.testng.Assert.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * Lesson 8: TestNG runs a test once per Excel row.
 *
 * <p>The Calculator sheet has one test case per row and a {@code run} column (Y/N), a common way
 * to switch cases off without deleting them.
 */
public class ExcelDataProviderTest {

    static final String LESSON_DATA = "src/test/resources/test-data/lesson-data.xlsx";

    /**
     * The classic form: {@code Object[][]}, one inner array per test run. Each inner array holds
     * the test method's arguments, in order. Rows with run = N are left out.
     */
    @DataProvider(name = "calculatorCases")
    public static Object[][] calculatorCases() throws IOException {
        List<Object[]> cases = new ArrayList<>();
        for (Map<String, String> row : rows()) {
            if (row.get("run").equalsIgnoreCase("Y")) {
                cases.add(new Object[] {
                    Long.parseLong(row.get("a")), Long.parseLong(row.get("b")),
                    row.get("operation"), Long.parseLong(row.get("expected"))});
            }
        }
        return cases.toArray(Object[][]::new);
    }

    @Test(dataProvider = "calculatorCases")
    public void calculatesEachRow(long firstOperand, long secondOperand, String operation, long expected) {
        assertEquals(Calculator.calculate(firstOperand, secondOperand, operation), expected, firstOperand + " " + operation + " " + secondOperand);
    }

    /**
     * The lazy form: an {@code Iterator<Object[]>}. TestNG asks for the next row only when it is
     * about to run it, which suits very large sheets. A map argument keeps the test independent
     * of column order.
     *
     * <p>{@code parallel = true} would run rows on several threads. That is safe here because
     * each row is independent and {@link ExcelUtils} has no shared static state any more.
     */
    @DataProvider(name = "calculatorRows")
    public static Iterator<Object[]> calculatorRows() throws IOException {
        return rows().stream()
                .filter(row -> row.get("run").equalsIgnoreCase("Y"))
                .map(row -> new Object[] {row})
                .iterator();
    }

    @Test(dataProvider = "calculatorRows")
    public void calculatesEachRowFromAMap(Map<String, String> row) {
        long result = Calculator.calculate(
                Long.parseLong(row.get("a")), Long.parseLong(row.get("b")), row.get("operation"));
        assertEquals(result, Long.parseLong(row.get("expected")), row.toString());
    }

    @Test
    public void rowsSwitchedOffAreNotRun() throws IOException {
        assertEquals(rows().size(), 6);
        assertEquals(calculatorCases().length, 5, "the divide-by-zero row has run = N");
    }

    private static List<Map<String, String>> rows() throws IOException {
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(LESSON_DATA, "Calculator");
            return excel.readAllRows();
        }
    }
}
