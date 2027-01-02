package io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Builds the cricket scorecard workbook that the worked example reads.
 *
 * <p>Chennai Chargers are chasing 251 against Mumbai Mavericks and are 182 for 3 after 32 overs.
 * The teams and players are made up. The workbook has three sheets:
 * <ul>
 *   <li><b>Batting</b>: one row per batter. {@code strikeRate} is an Excel formula,
 *       {@code expectedStrikeRate} is the number the scorer wrote down, and {@code result} is empty
 *       until a test run fills in PASS or FAIL (in a copy, never in this file).</li>
 *   <li><b>Bowling</b>: one row per bowler, with formulas for {@code overs} and {@code economy}.</li>
 *   <li><b>Summary</b>: the score, overs, runs needed and balls left, worked out by formulas that
 *       read the other two sheets.</li>
 * </ul>
 *
 * <p>The workbook is built by code, so every run starts from the same file and a change to the data
 * shows up as a readable line in Git. On a real project a tester types such a sheet in Excel and
 * commits the {@code .xlsx}, like {@code src/test/resources/test-data/lesson-data.xlsx}. To look at it,
 * run {@link #main(String[])} from your IDE (or any test in this package) and open
 * {@code target/test-data/cricket-scorecard.xlsx} in Excel or LibreOffice.
 */
public final class ScorecardWorkbook {

    /** Where the tests build the workbook. Under target/, so it is never committed. */
    public static final Path FILE = Path.of("target/test-data/cricket-scorecard.xlsx");

    public static final String BATTING = "Batting";
    public static final String BOWLING = "Bowling";
    public static final String SUMMARY = "Summary";

    /** The chase: Chennai Chargers need 251 to win a 50-over match. */
    static final String TEAM = "Chennai Chargers";
    static final int TARGET = 251;
    static final int BALLS_IN_THE_INNINGS = 50 * 6;

    /** One line of the batting card, as the scorer wrote it. */
    record BattingLine(String batter, String dismissal, int runs, int balls, int fours, int sixes,
                       double expectedStrikeRate) { }

    /** One line of the bowling card. Overs are kept as balls: 7.2 overs is 44 balls, not 7.2 of anything. */
    record BowlingLine(String bowler, int balls, int runs, int wickets, double expectedEconomy) { }

    static final List<BattingLine> BATTING_CARD = List.of(
            new BattingLine("Arjun Mehta", "c Khan b Desai", 52, 61, 6, 1, 85.2),
            new BattingLine("Dev Sharma", "lbw b Pillai", 13, 17, 2, 0, 76.5),
            new BattingLine("Nikhil Joshi", "b Desai", 22, 19, 3, 1, 115.8),
            new BattingLine("Rohan Iyer", "not out", 64, 58, 7, 2, 110.3),
            new BattingLine("Kabir Nair", "not out", 31, 37, 2, 0, 83.8));

    static final List<BowlingLine> BOWLING_CARD = List.of(
            new BowlingLine("Imran Khan", 42, 38, 0, 5.43),
            new BowlingLine("Suresh Desai", 42, 35, 2, 5.00),
            new BowlingLine("Sanjay Pillai", 36, 31, 1, 5.17),
            new BowlingLine("Aditya Rao", 36, 40, 0, 6.67),
            new BowlingLine("Manoj Kulkarni", 36, 38, 0, 6.33));

    private ScorecardWorkbook() {
        // Only static methods: no instances.
    }

    /** Builds the workbook and prints where it is. */
    public static void main(String[] args) throws IOException {
        System.out.println("Scorecard written to " + create(FILE).toAbsolutePath());
    }

    /**
     * Writes the scorecard workbook to {@code file}, replacing any older copy.
     *
     * @return {@code file}, so a caller can write {@code Path scorecard = create(FILE)}
     */
    public static Path create(Path file) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            CellStyle header = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            header.setFont(bold);
            // Create each style once and share it: a new style per cell soon runs out (lesson 4).
            CellStyle oneDecimal = numberStyle(workbook, "0.0");
            CellStyle twoDecimals = numberStyle(workbook, "0.00");

            writeBatting(workbook.createSheet(BATTING), header, oneDecimal);
            writeBowling(workbook.createSheet(BOWLING), header, twoDecimals);
            writeSummary(workbook.createSheet(SUMMARY), header);

            // POI writes the formula text but does not calculate it. Excel shows the value saved with
            // the formula (its "cached" result), so work every formula out now, before saving.
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();

            Files.createDirectories(file.toAbsolutePath().getParent());
            try (OutputStream outputStream = Files.newOutputStream(file)) {
                workbook.write(outputStream);
            }
        }
        return file;
    }

    private static void writeBatting(Sheet sheet, CellStyle header, CellStyle oneDecimal) {
        headerRow(sheet, header, "batter", "dismissal", "runs", "balls", "fours", "sixes",
                "strikeRate", "expectedStrikeRate", "result");
        for (int i = 0; i < BATTING_CARD.size(); i++) {
            BattingLine line = BATTING_CARD.get(i);
            Row row = sheet.createRow(i + 1);
            int excelRow = i + 2;   // POI counts rows from 0, Excel from 1: POI row 1 is Excel row 2
            row.createCell(0).setCellValue(line.batter());
            row.createCell(1).setCellValue(line.dismissal());
            row.createCell(2).setCellValue(line.runs());
            row.createCell(3).setCellValue(line.balls());
            row.createCell(4).setCellValue(line.fours());
            row.createCell(5).setCellValue(line.sixes());
            // Strike rate = runs x 100 / balls, to one decimal. 0 off 0 balls gives 0, not #DIV/0!.
            row.createCell(6).setCellFormula("IF(D" + excelRow + "=0,0,ROUND(C" + excelRow + "*100/D" + excelRow + ",1))");
            row.getCell(6).setCellStyle(oneDecimal);
            row.createCell(7).setCellValue(line.expectedStrikeRate());
            row.getCell(7).setCellStyle(oneDecimal);
            // Column 8, result, stays empty here.
        }
        sheet.createFreezePane(0, 1);
        widths(sheet, 16, 16, 7, 7, 7, 7, 11, 19, 9);
    }

    private static void writeBowling(Sheet sheet, CellStyle header, CellStyle twoDecimals) {
        headerRow(sheet, header, "bowler", "balls", "runs", "wickets", "overs", "economy", "expectedEconomy");
        for (int i = 0; i < BOWLING_CARD.size(); i++) {
            BowlingLine line = BOWLING_CARD.get(i);
            Row row = sheet.createRow(i + 1);
            int excelRow = i + 2;
            row.createCell(0).setCellValue(line.bowler());
            row.createCell(1).setCellValue(line.balls());
            row.createCell(2).setCellValue(line.runs());
            row.createCell(3).setCellValue(line.wickets());
            // 44 balls are 7 overs and 2 balls, written "7.2". A text formula: & joins values into text.
            row.createCell(4).setCellFormula("INT(B" + excelRow + "/6)&\".\"&MOD(B" + excelRow + ",6)");
            // Economy = runs given away per 6 balls, to two decimals.
            row.createCell(5).setCellFormula("IF(B" + excelRow + "=0,0,ROUND(C" + excelRow + "*6/B" + excelRow + ",2))");
            row.getCell(5).setCellStyle(twoDecimals);
            row.createCell(6).setCellValue(line.expectedEconomy());
            row.getCell(6).setCellStyle(twoDecimals);
        }
        sheet.createFreezePane(0, 1);
        widths(sheet, 16, 7, 7, 9, 7, 9, 16);
    }

    /** Formulas that read the other sheets: Batting!C2:C6 means cells C2 to C6 of the Batting sheet. */
    private static void writeSummary(Sheet sheet, CellStyle header) {
        int lastBatter = BATTING_CARD.size() + 1;
        int lastBowler = BOWLING_CARD.size() + 1;
        String runs = "SUM(Batting!C2:C" + lastBatter + ")";
        String wickets = "COUNTIF(Batting!B2:B" + lastBatter + ",\"<>not out\")";   // every batter who is out
        String balls = "SUM(Bowling!B2:B" + lastBowler + ")";

        headerRow(sheet, header, "item", "value");
        text(sheet.createRow(1), "team").createCell(1).setCellValue(TEAM);
        text(sheet.createRow(2), "target").createCell(1).setCellValue(TARGET);
        text(sheet.createRow(3), "score").createCell(1).setCellFormula("\"CHE \"&" + runs + "&\"/\"&" + wickets);
        text(sheet.createRow(4), "overs").createCell(1).setCellFormula("INT(" + balls + "/6)&\".\"&MOD(" + balls + ",6)");
        text(sheet.createRow(5), "runsNeeded").createCell(1).setCellFormula("B3-" + runs);
        text(sheet.createRow(6), "ballsLeft").createCell(1).setCellFormula(BALLS_IN_THE_INNINGS + "-" + balls);
        widths(sheet, 12, 18);
    }

    private static CellStyle numberStyle(Workbook workbook, String format) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat(format));
        return style;
    }

    private static void headerRow(Sheet sheet, CellStyle style, String... names) {
        Row row = sheet.createRow(0);
        for (int c = 0; c < names.length; c++) {
            row.createCell(c).setCellValue(names[c]);
            row.getCell(c).setCellStyle(style);
        }
    }

    private static Row text(Row row, String label) {
        row.createCell(0).setCellValue(label);
        return row;
    }

    /** Column widths in characters. POI counts widths in 1/256 of a character. */
    private static void widths(Sheet sheet, int... characters) {
        for (int c = 0; c < characters.length; c++) {
            sheet.setColumnWidth(c, characters[c] * 256);
        }
    }
}
