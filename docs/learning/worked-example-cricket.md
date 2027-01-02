# Worked example: the cricket scorecard workbook

Your first real data-driven test, one step at a time, on a sheet you already know how to read: a
cricket scorecard. About 30 minutes. The teams and players are made up, and nothing here needs a
browser or a web site.

- **Workbook builder:** [`ScorecardWorkbook.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/ScorecardWorkbook.java)
  writes `target/test-data/cricket-scorecard.xlsx`
- **Code:** [`lesson00_cricket_worked_example`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example)
- **Run it all:** `./mvnw test -Dtest='io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example.**'`
- **Results:** `target/test-results/cricket-scorecard-results.xlsx`, with PASS or FAIL for every batter

## The match

Chennai Chargers are chasing 251 against Mumbai Mavericks in a 50-over match. After 32 overs they
are 182 for 3. Rohan Iyer (64 off 58 balls) and Kabir Nair (31 off 37) are batting. The workbook has
three sheets:

| Sheet | One row per | Formulas |
| --- | --- | --- |
| Batting | batter | `strikeRate` (column G); `expectedStrikeRate` is what the scorer wrote down; `result` is empty |
| Bowling | bowler | `overs` (44 balls is 7.2 overs) and `economy` (runs per 6 balls) |
| Summary | item | score, overs, runs needed and balls left, worked out from the other two sheets |

```mermaid
sequenceDiagram
  participant T as CricketScorecardTest
  participant W as ScorecardWorkbook
  participant F as cricket-scorecard.xlsx
  participant E as ExcelUtils
  participant C as Results copy
  T->>W: create(FILE)
  W->>F: three sheets, formulas, evaluateAll, save
  T->>C: copy the file to target/test-results
  T->>E: batters(): read every Batting row
  E->>F: getRowData(row), formulas worked out
  E-->>T: Batter "Rohan Iyer", 64, 58, strikeRate "110.3"
  T->>T: assertEquals(strikeRate, expectedStrikeRate)
  T->>E: setCellValue(row, "result", "PASS")
  E->>C: save the copy
```

## Step 0: test it by hand first

Build the workbook once (run the test command above, or run `ScorecardWorkbook.main` from your IDE)
and open `target/test-data/cricket-scorecard.xlsx` in Excel or LibreOffice. Write down what you
expect before you look:

| You look at | You expect |
| --- | --- |
| Batting, cell G5 (Rohan Iyer's strike rate) | `110.3`, and the formula `=IF(D5=0,0,ROUND(C5*100/D5,1))` |
| Bowling, Sanjay Pillai's row | 36 balls, `6.0` overs, economy `5.17` |
| Summary | `CHE 182/3`, overs `32.0`, runs needed `69`, balls left `108` |
| Change Iyer to 68 runs off 59 balls (a FOUR off the next ball) | Strike rate `115.3`, score `CHE 186/3`, overs `32.1` |

This table is a set of **test cases**: what to look at and what should be there. The rest of this
page turns each row into code. Close the file without saving afterwards.

## Step 1: test the arithmetic without a workbook

A strike rate is runs for every 100 balls: 64 off 58 is `64 x 100 / 58 = 110.3`. That is a rule,
not something only Excel can show, so it gets a plain Java test that runs in milliseconds.

[`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/StrikeRate.java):

```java
return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
```

[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/StrikeRateTest.java)
checks the rounding and three edge cases a scorer knows: 0 off 0 balls (no division by zero), a duck
(0 off 4) and negative runs (refused with a clear message).

```java
assertEquals(StrikeRate.of(64, 58).toString(), "110.3");   // 110.344... rounds down
assertEquals(StrikeRate.of(0, 0).toString(), "0.0");       // in, but has not faced a ball yet
```

Run it: `./mvnw test -Dtest=StrikeRateTest`.

**Why first:** the fastest, most stable tests check the rules. Keep the workbook for what only a
workbook can show: its sheets, its formulas and its layout.

## Step 2: build the workbook by code

`ScorecardWorkbook.create` makes the three sheets with `new XSSFWorkbook()`, a bold header style
and a `0.0` number format, each created once and shared (lesson 4):

```java
row.createCell(6).setCellFormula("IF(D" + excelRow + "=0,0,ROUND(C" + excelRow + "*100/D" + excelRow + ",1))");
```

POI counts rows from 0 and Excel from 1, so POI row 4 is Excel row 5: that is why the code keeps an
`excelRow` next to the POI row. Before saving, it calls `evaluateAll()`, so every formula's result is
saved in the file too.

The first test checks the shape: three sheets with the right names, the right headers, five batters.

```java
assertEquals(excel.getHeaders(), List.of("batter", "dismissal", "runs", "balls", "fours", "sixes",
        "strikeRate", "expectedStrikeRate", "result"));
```

**Why by code:** every run starts from the same file, the test data is readable in Git, and nothing
depends on a file someone forgot to commit. On a real project a tester types the sheet in Excel and
commits the `.xlsx`, like `lesson-data.xlsx`.

## Step 3: a formula and its saved result

`strikeRateIsAFormulaWithItsResultSaved` reads Iyer's cell G5 without working anything out:

```java
assertEquals(iyer.getCellType(), CellType.FORMULA);
assertEquals(iyer.getCellFormula(), "IF(D5=0,0,ROUND(C5*100/D5,1))");
assertEquals(iyer.getNumericCellValue(), 110.3, 0.0001);   // the cached result
```

A formula cell holds two things: the formula text, and the last result, called the **cached
result**. Excel shows the cached result when it opens the file. This is lesson 3.

## Step 4: one test run per batter (a data provider)

The `batters` data provider reads every Batting row with `ExcelUtils.getRowData` and turns it into
a [`Batter`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/Batter.java)
record. The record refuses a row no real scorecard could have, such as more runs in fours and sixes
than runs in total (lesson 9).

```java
@Test(dataProvider = "batters")
public void strikeRateFormulaMatchesTheScorecard(Batter batter) {
    assertEquals(batter.strikeRate(), batter.expectedStrikeRate(), batter + ": the strikeRate formula");
    assertEquals(StrikeRate.of(batter.runs(), batter.balls()).toString(), batter.expectedStrikeRate(),
            batter + ": StrikeRate.of");
}
```

TestNG runs it five times, once per batter, with one report line each. Each run checks the formula
against the scorer's number and against the Java rule from step 1, so a wrong formula and a wrong
note cannot agree by accident. This is **data-driven testing** (lesson 8).

## Step 5: the bowlers and the summary (formulas across sheets)

The `bowlers` data provider is the other kind: a lazy `Iterator` of `header -> value` maps. Each run
checks the economy formula and that the overs are whole overs and balls left over: 36 balls is
`6.0` overs, and 37 balls is `6.1`, because an over has 6 balls.

The Summary sheet's formulas read the other sheets. `Batting!C2:C6` means cells C2 to C6 of the
Batting sheet:

```java
String runs = "SUM(Batting!C2:C" + lastBatter + ")";
String wickets = "COUNTIF(Batting!B2:B" + lastBatter + ",\"<>not out\")";   // every batter who is out
```

`summaryAddsUpTheOtherSheets` checks `CHE 182/3`, overs `32.0`, `69` runs needed and `108` balls left.

## Step 6: the next ball (change inputs and work the formulas out again)

Over 33, ball 1: Sanjay Pillai to Rohan Iyer, FOUR. `aFourOffTheNextBallRecalculatesTheFormulas`
changes four cells in memory: Iyer 68 runs off 59 balls, Pillai 37 balls for 35 runs. Then:

```java
FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
evaluator.evaluateAll();
```

POI does not recalculate by itself, so without `evaluateAll()` the saved results would still show the
old ball. The test checks Iyer's new strike rate `115.3`, Pillai's economy `5.68` and overs `6.1`, then
saves the workbook and checks the Summary: `CHE 186/3` after `32.1` overs. This is lesson 5.

## Step 7: PASS or FAIL into the result column of a copy

Before the tests, `buildTheScorecard` copies the workbook to
`target/test-results/cricket-scorecard-results.xlsx`. After each batter's run, `recordResult` (an
`@AfterMethod`) writes the outcome:

```java
String outcome = result.isSuccess() ? "PASS" : "FAIL";
resultsWorkbook.setCellValue(batter.rowNumber(), "result", outcome, resultsFile.toString());
```

`everyBatterHasAResultInTheCopy` checks that every batter has PASS or FAIL in the copy, and that the
scorecard itself was never changed. Open the copy in Excel to see the result column filled in. This
is the same pattern as the Selenium form test in lesson 11.

## Break it on purpose

Each change below in `ScorecardWorkbook.java` makes exactly one test fail. Make it, run the tests,
read the failure, then put it back.

1. In `BATTING_CARD`, change Rohan Iyer's expected strike rate from `110.3` to `110.4`. One run of
   `strikeRateFormulaMatchesTheScorecard` fails, and the results copy says FAIL for Iyer.
2. In `create`, delete the line that calls `evaluateAll()`. `strikeRateIsAFormulaWithItsResultSaved`
   fails: no result was saved with the formula. (`ExcelUtils` still passes its tests, because it works
   formulas out when it reads them.)
3. Change `TARGET` from `251` to `250`. `summaryAddsUpTheOtherSheets` fails: 68 runs needed, not 69.

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | A rule tested without a workbook | [Chapter 0](00-start-from-zero.md) |
| 2 | Creating a workbook, shared styles, 0-based rows | [Chapter 2](02-writing.md), [Chapter 1](01-reading.md) |
| 3 | Formula cells and cached results | [Chapter 1](01-reading.md) |
| 4 | `Object[][]` data provider, rows to records | [Chapter 3](03-data-driven-tests.md) |
| 5 | `Iterator` data provider, formulas across sheets | [Chapter 3](03-data-driven-tests.md), [Chapter 1](01-reading.md) |
| 6 | Changing inputs and recalculating | [Chapter 2](02-writing.md) |
| 7 | Writing results to a copy | [Chapter 4](04-selenium-form.md) |
