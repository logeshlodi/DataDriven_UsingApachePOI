# Chapter 1: reading (lessons 1 to 3)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** open any workbook, read any cell as the text Excel shows, and loop over rows without counting wrong

## The big picture

```mermaid
flowchart LR
  F[File .xlsx or .xls] -->|WorkbookFactory| W[Workbook]
  W -->|getSheet by name| S[Sheet]
  S -->|getRow, from 0| R[Row]
  R -->|getCell, from 0| C[Cell]
  C --> T{Which type?<br/>lesson 3}
  T -->|text, number, date| DF[DataFormatter:<br/>the text Excel shows]
  T -->|formula| EV[cached result or<br/>FormulaEvaluator]
```

## Idea: open a workbook and read one cell (lesson 1)

### What it is

`WorkbookFactory.create(file)` opens a workbook. You then walk down: `getSheet("STUDENT_DATA")`,
`getRow(1)`, `getCell(0)`, and read the value.

### Why we need it

Every Excel test starts here. If you pick the wrong sheet, row or cell, every check after it is
about the wrong data.

### Cricket comparison

Finding one number in a scorebook: open the book, turn to the right innings, go to the batter's
line, look in the runs box. Skip a step and you read the wrong batter.

### In this repository

[`ReadCellsTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson01_reading/ReadCellsTest.java):

- `openAnXlsxFileAndReadACell` reads Asha from cell A2 of `student-data.xlsx`.
- `workbookFactoryOpensAnyExcelFormat` shows that `WorkbookFactory` looks inside the file, not at its
  name, and picks the right class for `.xlsx` or `.xls`.
- `missingSheetsRowsAndCellsAreNull` shows what you get for a sheet, row or cell that is not there:
  `null`, not an error.

Run it: `./mvnw test -Dtest=ReadCellsTest`.

### Common mistake

Getting a sheet by position (`getSheetAt(0)`). Someone adds a tab in front, and the test reads the
wrong sheet without any error. Get sheets by name.

## Idea: DataFormatter, the text Excel shows (lesson 1)

### What it is

`DataFormatter.formatCellValue(cell)` returns a cell's value as the text you see in Excel, whatever
its type.

### Why we need it

A mobile number typed in Excel is stored as the number `9.876500001E9`. Asking for a string throws
an exception, and the raw number is not what the person typed. `DataFormatter` gives `"9876500001"`.

### Cricket comparison

The big screen at the ground shows `110.3`, not `110.34482758...`. The scorer keeps the exact
number; the screen shows it the way people read it. `DataFormatter` is the big screen.

### In this repository

`ReadCellsTest.numbersNeedDataFormatterNotGetStringCellValue` shows all three: the exception, the raw
number and the formatted text. `ExcelUtils.getCellData` uses `DataFormatter` for every cell.

### Common mistake

Calling `getStringCellValue()` on every cell because "it is all text in my sheet". Numbers, dates and
true/false are not text. Use `DataFormatter`, or `ExcelUtils.getCellData`.

## Idea: loops and counts (lesson 2)

### What it is

A `Sheet` can be looped over row by row, and a `Row` cell by cell, with a for-each loop. Two methods
count rows: `getLastRowNum()` is the index of the last row, and `getPhysicalNumberOfRows()` is how
many rows exist.

### Why we need it

A data-driven test reads every row. Count one too many and you read an empty row; one too few and
you skip the last test case.

### Cricket comparison

"Over 32" is the 32nd over, but the overs are numbered from 1. Ball numbers inside an over go from 1
to 6. Mix up "number" and "count" and you bowl a seven-ball over. POI's `getLastRowNum()` is a
number, not a count.

### In this repository

[`IterateRowsTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson02_iterating/IterateRowsTest.java):
`rowCountsAreIndexesNotSizes` shows that a header plus 6 cases gives `getLastRowNum()` 6 and
`getPhysicalNumberOfRows()` 7. `getLastCellNum()` is one past the last cell: 5 for columns A to E.

### Common mistake

Writing `for (int r = 0; r < sheet.getLastRowNum(); r++)`. It reads the header as data and misses the
last row. Start at 1 and use `<=`, as `ExcelUtils.readAllRows` does.

## Idea: missing cells (lesson 2)

### What it is

A cell nobody typed in does not exist in the file. `getCell` returns `null` for it, and a for-each
loop over the row skips it.

### Why we need it

Test data always has gaps: an empty remark, an optional field. Code that expects every cell to be
there fails with a `NullPointerException` on the first gap.

### Cricket comparison

A batter who did not bat has no line for balls faced, not a zero. "Did not bat" and "out for 0 off 0"
are different things, and a scorer writes them differently.

### In this repository

`IterateRowsTest.theCellIteratorSkipsEmptyCells` counts only 5 cells in Vikram's row, because the
remark is empty. `missingCellPolicyDecidesWhatAnEmptyCellReturns` uses
`MissingCellPolicy.CREATE_NULL_AS_BLANK` to get a blank cell instead of `null`.

### Common mistake

Reading column 5 with a for-each loop. The loop never reaches a cell that does not exist, so the
value is silently missing. Read by index, or by header name with `ExcelUtils.getCellData(row, "remarks")`.

## Idea: cell types, dates and formulas (lesson 3)

### What it is

Every cell has a `CellType`: text (`STRING`), `NUMERIC`, `BOOLEAN`, `FORMULA`, `BLANK` or `ERROR`. A
date is a number with a date format. A formula cell keeps its formula text and, next to it, the last
result Excel worked out: its **cached result**.

### Why we need it

Each type has its own getter. Read a date as a number and you get `46095.0`. Read a formula without
thinking and you may get an old result.

### Cricket comparison

A scoreboard shows the total, but the total is a sum of the batting card. The board's number is the
cached result: right as long as nobody changes a batter's runs without updating the board.

### In this repository

[`CellTypesTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson03_celltypes/CellTypesTest.java):

- `describe` is a `switch` over `CellType`, the standard way to read a cell of unknown type.
- `datesAreNumbersWithADateFormat` uses `DateUtil.isCellDateFormatted` and `getLocalDateTimeCellValue`.
- `formulasHaveACachedResultAndCanBeRecalculated` reads `=AVERAGE(B2:B4)` three ways: its text, its
  cached result, and a fresh result from a `FormulaEvaluator`.

The worked example's strike rate column is a formula too:
[step 3](worked-example-cricket.md#step-3-a-formula-and-its-saved-result).

### Common mistake

Trusting the cached result after a change. POI does not recalculate by itself. Use a
`FormulaEvaluator` when you read, or call `evaluateAll()` before you save (lesson 5).

## Try it yourself

1. Run all three lessons: `./mvnw test -Dtest='ReadCellsTest,IterateRowsTest,CellTypesTest'`.
2. In `ReadCellsTest`, read Vikram's email from `student-data.xlsx`, first by row and column number,
   then with `ExcelUtils.getCellData(row, "email")`.
3. Add a case to `CellTypesTest.describe` that returns the formula's text as well as its result.

## Quiz

1. Excel cell D3: which row and column numbers does POI use?
   <details><summary>Answer</summary>Row 2, column 3. Both count from 0.</details>
2. What does `getStringCellValue()` do on a number cell?
   <details><summary>Answer</summary>It throws <code>IllegalStateException</code>. Use <code>DataFormatter</code> instead.</details>
3. A sheet has a header and 6 data rows. What is `getLastRowNum()`?
   <details><summary>Answer</summary>6: the index of the last row, which here equals the number of data rows.</details>
4. How does POI store a date?
   <details><summary>Answer</summary>As a number (days since 1900) with a date format. <code>DateUtil.isCellDateFormatted</code> tells you it is a date.</details>
5. What is a formula's cached result?
   <details><summary>Answer</summary>The value saved in the file next to the formula, from the last time it was worked out. It can be out of date.</details>

## Summary

- Workbook, sheet by name, row, cell: every index starts at 0.
- `DataFormatter` gives the text Excel shows.
- `getLastRowNum()` is an index, not a count.
- Missing cells are `null`; choose a `MissingCellPolicy` or read by header.
- Formulas have a cached result; an evaluator works them out again.

## Next

[Chapter 2: writing](02-writing.md). Interview questions for lessons 1 to 3 are in sections 1 and 2
of [interview-prep.md](../interview-prep.md).
