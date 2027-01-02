# Chapter 3: data-driven tests (lessons 8 to 10)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 1: reading](01-reading.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** feed a TestNG test from Excel, turn rows into checked Java objects, and use one helper for every sheet

## The big picture

```mermaid
flowchart LR
  X[Sheet: one test case per row] -->|ExcelUtils.readAllRows| M["Map: header to value"]
  M -->|run = Y only| DP["@DataProvider<br/>lesson 8"]
  M -->|fromRow| REC[Record with checks<br/>lesson 9]
  REC --> DP
  DP -->|one run per row| T["@Test method"]
  T --> REP[One report line per row]
  T -->|PASS or FAIL| COPY[Result column in a copy]
```

## Idea: a TestNG data provider (lesson 8)

### What it is

A **data provider** is a method marked `@DataProvider` that returns the rows for a test. The test
says `@Test(dataProvider = "calculatorCases")`, and TestNG runs it once per row, with that row's
values as the method's arguments.

### Why we need it

One test method covers every case in the sheet. Each row is its own line in the report, so one bad
row does not hide the others.

### Cricket comparison

A bowling machine loaded with a list of deliveries. The batter faces each one and the coach marks
each ball good or bad on its own. One edge to slip does not cancel the five good drives before it.

### In this repository

[`ExcelDataProviderTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson08_dataprovider/ExcelDataProviderTest.java)
shows two kinds of provider for the Calculator sheet:

- `calculatorCases` returns `Object[][]`: one inner array per run, holding the arguments in order.
- `calculatorRows` returns an `Iterator<Object[]>`: TestNG asks for the next row only when it is about
  to run it, and each row is a `header -> value` map.

The worked example uses both: `batters` is an `Object[][]` and `bowlers` is an `Iterator`, see
[step 4](worked-example-cricket.md#step-4-one-test-run-per-batter-a-data-provider).

### Common mistake

Looping over the rows inside one `@Test`. The first failing row stops the loop, and the report shows
one failure instead of which rows failed. Let the data provider do the loop.

## Idea: a run column (lesson 8)

### What it is

A `run` column with `Y` or `N` in each row. The data provider leaves out the `N` rows.

### Why we need it

Sometimes a case must wait, for example while a bug is being fixed. Setting `N` keeps the row and its
history, instead of deleting it and forgetting it.

### Cricket comparison

A squad list with the players who are resting marked. They stay in the squad; they just do not play
this match.

### In this repository

`rowsSwitchedOffAreNotRun` checks that the sheet has 6 rows but only 5 run: the divide-by-zero row has
`run = N`.

### Common mistake

Leaving a row on `N` for months. A switched-off case tests nothing. Keep a reason next to it and
switch it back on when the fix is in.

## Idea: rows to records, checked early (lesson 9)

### What it is

A small method, `fromRow`, turns one row's map into a Java **record** with real types (`int`,
`boolean`, `LocalDate`). The record's constructor refuses values that cannot be right.

### Why we need it

Tests that pass `Map<String, String>` around are full of `Integer.parseInt` and magic column numbers.
A typo in the sheet, such as a score of 820, then fails far away with a confusing message.

### Cricket comparison

The match referee checks the team sheet before the toss. Eleven names, all registered, one captain.
A mistake found at the toss is a quick fix; found in the 40th over it is a crisis.

### In this repository

[`RowToRecordTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson09_mapping/RowToRecordTest.java):
`ExamResult` refuses a score outside 0 to 100. `badDataFailsEarlyWithAClearMessage` shows the
message "score must be 0-100, was 820". In the worked example,
[`Batter.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/Batter.java)
refuses a batter with more runs in boundaries than runs in total.

### Common mistake

Checking nothing in the record. It then only hides the parsing; the bad data still reaches the test.
Put the rules a real sheet must follow in the constructor.

## Idea: one helper for every sheet (lesson 10)

### What it is

[`ExcelUtils.java`](../../src/main/java/io/github/logeshlodi/apachepoi/excel/ExcelUtils.java) wraps
the POI calls a test needs: `setExcelFile`, `getCellData` by number or by header, `getRowCountInSheet`,
`getRowData`, `readAllRows` and `setCellValue`.

### Why we need it

Without it, every test repeats the same twenty lines of opening, formatting and closing. With it, a
test reads `excel.getCellData(1, "firstName")`.

### Cricket comparison

The team's scorer. Every player asks the same person for their numbers, and the scorer always reads
the book the same way. Nobody keeps their own private scorebook.

### In this repository

[`ExcelUtilsTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/excel/ExcelUtilsTest.java)
checks the helper itself: `findsColumnsByHeaderName`, `missingRowsAndCellsAreEmptyNotNull`,
`opensOldXlsFilesToo`, `writesValuesAndCreatesMissingRowsAndCells`. It is `AutoCloseable`, so tests use
it in try-with-resources, and each object keeps its own workbook, so parallel rows cannot mix up sheets.

### Common mistake

Keeping the workbook in `static` fields, as the 2021 version did. Two tests running at the same time
then read each other's sheet. See the story in [interview-prep.md](../interview-prep.md).

## Try it yourself

1. Run the three lessons: `./mvnw test -Dtest='ExcelDataProviderTest,RowToRecordTest,ExcelUtilsTest'`.
2. Copy `lesson-data.xlsx` to a scratch folder, switch a Calculator row to `run = N`, and point
   `ExcelDataProviderTest.LESSON_DATA` at your copy. How many runs are left? Put it back afterwards.
3. Add `getColumnData(String header)` to `ExcelUtils` that returns one column as a list, with a test.

## Quiz

1. What does an `Object[][]` data provider return?
   <details><summary>Answer</summary>One inner array per test run; each inner array holds the test method's arguments in order.</details>
2. When is an `Iterator<Object[]>` provider better?
   <details><summary>Answer</summary>For very large sheets: TestNG asks for one row at a time instead of loading them all first.</details>
3. Why map a row to a record?
   <details><summary>Answer</summary>Real types instead of strings, no magic column numbers, and bad data fails early with the row number.</details>
4. When is `parallel = true` on a data provider safe?
   <details><summary>Answer</summary>When every row is independent and nothing is shared between threads, such as static fields in a helper.</details>

## Summary

- `@DataProvider` gives one test run and one report line per row.
- `Object[][]` is simple; an `Iterator` is lazy.
- A `run` column switches cases off without deleting them.
- Map rows to records and check them at the edge.
- Use one `AutoCloseable` helper with no static state.

## Next

[Chapter 4: the Selenium form](04-selenium-form.md). Interview questions for lessons 8 to 10 are in
section 5 of [interview-prep.md](../interview-prep.md).
