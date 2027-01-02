package io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.apachepoi.config.TestDataConfig;
import io.github.logeshlodi.apachepoi.excel.ExcelUtils;

/**
 * Worked example: a data-driven test on a cricket scorecard workbook, one idea at a time.
 *
 * <p>Chennai Chargers are 182 for 3 after 32 overs, chasing 251 against Mumbai Mavericks (made-up
 * teams and players). {@link ScorecardWorkbook} builds the workbook; this test reads it back:
 * <ol>
 *   <li>the sheets and headers are there;</li>
 *   <li>the strike rate is a formula, and its result is saved in the file;</li>
 *   <li>a data provider turns every Batting row into a {@link Batter}, and each row checks its
 *       strike rate formula against the scorer's number and against {@link StrikeRate};</li>
 *   <li>a second data provider checks every bowler's economy;</li>
 *   <li>the Summary sheet adds the other two sheets up;</li>
 *   <li>a FOUR off the next ball changes the inputs, and the formulas are worked out again;</li>
 *   <li>PASS or FAIL is written into the result column of a copy.</li>
 * </ol>
 * The walk-through is in {@code docs/learning/worked-example-cricket.md}. No browser and no web site.
 */
public class CricketScorecardTest {

    private final DataFormatter formatter = new DataFormatter();
    private ExcelUtils resultsWorkbook;
    private Path resultsFile;

    // alwaysRun = true: also runs when Maven selects tests by group.
    @BeforeClass(alwaysRun = true)
    public void buildTheScorecard() throws IOException {
        ScorecardWorkbook.create(ScorecardWorkbook.FILE);

        // Results go to a copy, so the scorecard itself never changes during a run.
        resultsFile = TestDataConfig.resultsFile("cricket-scorecard-results.xlsx");
        Files.createDirectories(resultsFile.toAbsolutePath().getParent());
        Files.copy(ScorecardWorkbook.FILE, resultsFile, StandardCopyOption.REPLACE_EXISTING);
        resultsWorkbook = new ExcelUtils();
        resultsWorkbook.setExcelFile(resultsFile.toString(), ScorecardWorkbook.BATTING);
    }

    @AfterClass(alwaysRun = true)
    public void closeTheResults() throws IOException {
        if (resultsWorkbook != null) {
            resultsWorkbook.close();
        }
    }

    // Step 1: the sheets and their headers.
    @Test
    public void hasBattingBowlingAndSummarySheets() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(ScorecardWorkbook.FILE.toFile(), null, true)) {
            assertEquals(workbook.getNumberOfSheets(), 3);
            assertEquals(workbook.getSheetName(0), "Batting");
            assertEquals(workbook.getSheetName(1), "Bowling");
            assertEquals(workbook.getSheetName(2), "Summary");
        }
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(ScorecardWorkbook.FILE.toString(), ScorecardWorkbook.BATTING);
            assertEquals(excel.getHeaders(), List.of("batter", "dismissal", "runs", "balls", "fours", "sixes",
                    "strikeRate", "expectedStrikeRate", "result"));
            assertEquals(excel.getRowCountInSheet(), 5, "five batters have batted");
        }
    }

    // Step 2: a formula cell holds the formula text and, separately, its last result.
    @Test
    public void strikeRateIsAFormulaWithItsResultSaved() throws IOException {
        try (Workbook workbook = WorkbookFactory.create(ScorecardWorkbook.FILE.toFile(), null, true)) {
            Cell iyer = workbook.getSheet(ScorecardWorkbook.BATTING).getRow(4).getCell(6);   // Excel cell G5

            assertEquals(iyer.getCellType(), CellType.FORMULA);
            assertEquals(iyer.getCellFormula(), "IF(D5=0,0,ROUND(C5*100/D5,1))");
            // The cached result: what Excel shows when it opens the file, read without calculating.
            assertEquals(iyer.getCachedFormulaResultType(), CellType.NUMERIC);
            assertEquals(iyer.getNumericCellValue(), 110.3, 0.0001);
            DataFormatter cached = new DataFormatter();
            cached.setUseCachedValuesForFormulaCells(true);   // without this, a formula cell shows its formula text
            assertEquals(cached.formatCellValue(iyer), "110.3");   // with the cell's "0.0" number format
        }
    }

    // Step 3: one test run per Batting row.
    @DataProvider(name = "batters")
    public static Object[][] batters() throws IOException {
        List<Object[]> rows = new ArrayList<>();
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(ScorecardWorkbook.FILE.toString(), ScorecardWorkbook.BATTING);
            for (int row = 1; row <= excel.getRowCountInSheet(); row++) {
                rows.add(new Object[] {Batter.fromRow(row, excel.getRowData(row))});
            }
        }
        return rows.toArray(Object[][]::new);
    }

    @Test(dataProvider = "batters")
    public void strikeRateFormulaMatchesTheScorecard(Batter batter) {
        // The formula's result (worked out by ExcelUtils) against the number the scorer wrote down ...
        assertEquals(batter.strikeRate(), batter.expectedStrikeRate(), batter + ": the strikeRate formula");
        // ... and against the same rule written in Java, so a wrong formula and a wrong note cannot agree.
        assertEquals(StrikeRate.of(batter.runs(), batter.balls()).toString(), batter.expectedStrikeRate(),
                batter + ": StrikeRate.of");
    }

    /** Writes PASS or FAIL into this batter's result column, in the copy. */
    @AfterMethod(alwaysRun = true)
    public void recordResult(ITestResult result) throws IOException {
        if (result.getParameters().length == 1 && result.getParameters()[0] instanceof Batter batter) {
            String outcome = result.isSuccess() ? "PASS" : "FAIL";
            resultsWorkbook.setCellValue(batter.rowNumber(), "result", outcome, resultsFile.toString());
        }
    }

    // Step 4: the other data provider style, a lazy Iterator of header -> value maps (lesson 8).
    @DataProvider(name = "bowlers")
    public static Iterator<Object[]> bowlers() throws IOException {
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(ScorecardWorkbook.FILE.toString(), ScorecardWorkbook.BOWLING);
            return excel.readAllRows().stream().map(row -> new Object[] {row}).iterator();
        }
    }

    @Test(dataProvider = "bowlers")
    public void economyFormulaMatchesTheScorecard(Map<String, String> bowler) {
        assertEquals(bowler.get("economy"), bowler.get("expectedEconomy"), bowler.get("bowler") + ": economy");
        int balls = Integer.parseInt(bowler.get("balls"));
        assertEquals(bowler.get("overs"), balls / 6 + "." + balls % 6, bowler.get("bowler") + ": overs");
    }

    // Step 5: formulas that read other sheets.
    @Test
    public void summaryAddsUpTheOtherSheets() throws IOException {
        Map<String, String> summary = summary(ScorecardWorkbook.FILE);

        assertEquals(summary.get("team"), "Chennai Chargers");
        assertEquals(summary.get("score"), "CHE 182/3");
        assertEquals(summary.get("overs"), "32.0");
        assertEquals(summary.get("runsNeeded"), "69");
        assertEquals(summary.get("ballsLeft"), "108");
    }

    // Step 6: change the inputs, then work the formulas out again (lesson 5).
    @Test
    public void aFourOffTheNextBallRecalculatesTheFormulas() throws IOException {
        Path nextBall = Path.of("target/lesson-output/cricket-next-ball.xlsx");
        Files.createDirectories(nextBall.getParent());

        Workbook workbook;
        try (InputStream inputStream = Files.newInputStream(ScorecardWorkbook.FILE)) {
            workbook = WorkbookFactory.create(inputStream);
        }
        try (workbook) {
            Sheet batting = workbook.getSheet(ScorecardWorkbook.BATTING);
            Sheet bowling = workbook.getSheet(ScorecardWorkbook.BOWLING);
            // Over 33, ball 1: Sanjay Pillai to Rohan Iyer, FOUR.
            batting.getRow(4).getCell(2).setCellValue(68);   // Iyer's runs: 64 -> 68
            batting.getRow(4).getCell(3).setCellValue(59);   // Iyer's balls: 58 -> 59
            bowling.getRow(3).getCell(1).setCellValue(37);   // Pillai's balls: 36 -> 37
            bowling.getRow(3).getCell(2).setCellValue(35);   // Pillai's runs: 31 -> 35

            // POI does not recalculate by itself: the saved results still show the old ball until
            // the formulas are worked out again, here for every formula in the workbook.
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            evaluator.evaluateAll();
            assertEquals(formatter.formatCellValue(batting.getRow(4).getCell(6), evaluator), "115.3");  // 68 x 100 / 59
            assertEquals(formatter.formatCellValue(bowling.getRow(3).getCell(5), evaluator), "5.68");   // 35 x 6 / 37
            assertEquals(formatter.formatCellValue(bowling.getRow(3).getCell(4), evaluator), "6.1");    // 6 overs, 1 ball

            try (var outputStream = Files.newOutputStream(nextBall)) {
                workbook.write(outputStream);
            }
        }
        Map<String, String> summary = summary(nextBall);
        assertEquals(summary.get("score"), "CHE 186/3");
        assertEquals(summary.get("overs"), "32.1");
    }

    // Step 7: the result column, filled in by recordResult above.
    @Test(dependsOnMethods = "strikeRateFormulaMatchesTheScorecard", alwaysRun = true)
    public void everyBatterHasAResultInTheCopy() throws IOException {
        try (ExcelUtils copy = new ExcelUtils(); ExcelUtils original = new ExcelUtils()) {
            copy.setExcelFile(resultsFile.toString(), ScorecardWorkbook.BATTING);
            original.setExcelFile(ScorecardWorkbook.FILE.toString(), ScorecardWorkbook.BATTING);
            for (int row = 1; row <= copy.getRowCountInSheet(); row++) {
                String result = copy.getCellData(row, "result");
                assertTrue(result.equals("PASS") || result.equals("FAIL"),
                        copy.getCellData(row, "batter") + " has result '" + result + "'");
                assertEquals(original.getCellData(row, "result"), "", "the scorecard itself is never changed");
            }
        }
    }

    /** The Summary sheet as {@code item -> value}, each value as Excel shows it. */
    private static Map<String, String> summary(Path file) throws IOException {
        Map<String, String> items = new LinkedHashMap<>();
        try (ExcelUtils excel = new ExcelUtils()) {
            excel.setExcelFile(file.toString(), ScorecardWorkbook.SUMMARY);
            for (Map<String, String> row : excel.readAllRows()) {
                items.put(row.get("item"), row.get("value"));
            }
        }
        return items;
    }
}
