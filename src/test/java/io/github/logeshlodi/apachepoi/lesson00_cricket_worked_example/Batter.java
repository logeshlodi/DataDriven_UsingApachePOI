package io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example;

import java.util.Map;

/**
 * One row of the Batting sheet as a Java object, checked before any test trusts it.
 *
 * <p>The numbers are typed ({@code int}), so a test reads {@code batter.runs()}, not
 * {@code getCellData(4, 2)}. The compact constructor refuses a row no real scorecard could have,
 * and names the row, so a typo in the sheet fails early with a clear message (lesson 9).
 *
 * @param rowNumber          the 0-based POI row the data came from, used to write the result back
 * @param strikeRate         the formula's result, as Excel shows it, for example {@code 110.3}
 * @param expectedStrikeRate the number the scorer wrote down, as Excel shows it
 */
public record Batter(int rowNumber, String name, String dismissal, int runs, int balls, int fours, int sixes,
                     String strikeRate, String expectedStrikeRate) {

    public Batter {
        if (name.isBlank()) {
            throw new IllegalArgumentException("row " + (rowNumber + 1) + ": the batter has no name");
        }
        if (runs < 0 || balls < 0) {
            throw new IllegalArgumentException("row " + (rowNumber + 1) + ": runs and balls cannot be negative");
        }
        if (fours * 4 + sixes * 6 > runs) {
            throw new IllegalArgumentException("row " + (rowNumber + 1) + ": " + name
                    + " has more runs in boundaries (" + (fours * 4 + sixes * 6) + ") than runs (" + runs + ")");
        }
    }

    /** Builds a batter from a {@code header -> value} map read by {@code ExcelUtils.getRowData}. */
    public static Batter fromRow(int rowNumber, Map<String, String> row) {
        return new Batter(rowNumber,
                row.get("batter"),
                row.get("dismissal"),
                Integer.parseInt(row.get("runs")),
                Integer.parseInt(row.get("balls")),
                Integer.parseInt(row.get("fours")),
                Integer.parseInt(row.get("sixes")),
                row.get("strikeRate"),
                row.get("expectedStrikeRate"));
    }

    /** Shown by TestNG and in the reports, so a failing row is easy to find in the sheet. */
    @Override
    public String toString() {
        return "row " + (rowNumber + 1) + ": " + name + " " + runs + " off " + balls;
    }
}
