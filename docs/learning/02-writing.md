# Chapter 2: writing (lessons 4 to 7)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 1: reading](01-reading.md)
- **By the end you can:** create and style a workbook, change one safely, choose `.xls` or `.xlsx`, and write a very large sheet

## The big picture

```mermaid
flowchart TB
  N[New workbook<br/>lesson 4] --> ST[Create styles once,<br/>share them]
  ST --> SAVE[Write to target/]
  E[Committed workbook] -->|copy first| CP[Copy under target/<br/>lesson 5]
  CP -->|read, close the file| MEM[Workbook in memory]
  MEM -->|change cells| EVAL[evaluateAll:<br/>formulas worked out again]
  EVAL --> SAVE
  BIG[100,000 rows<br/>lesson 7] -->|SXSSFWorkbook| SAVE
  SAVE --> FMT{.xls or .xlsx?<br/>lesson 6}
```

## Idea: create and style a workbook (lesson 4)

### What it is

`new XSSFWorkbook()` makes an empty `.xlsx` workbook in memory. You add sheets, rows and cells, give
cells a **style** (bold, a fill colour, a number or date format), and write it to a file.

### Why we need it

Tests often write files: a results sheet, a report for a manager, an input file for another system.
A file people open must look right, not just hold the right numbers.

### Cricket comparison

Printing the scorecard after the match. The numbers came from the scorer; the printer adds the bold
team names, the column headings and the "0.0" format for strike rates so people can read it.

### In this repository

[`CreateWorkbookTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson04_writing/CreateWorkbookTest.java)
builds `target/lesson-output/lesson04-report.xlsx` with a bold header, a date format, a percent
format, a merged title (`addMergedRegion`) and a frozen header row (`createFreezePane`). The worked
example's
[`ScorecardWorkbook.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson00_cricket_worked_example/ScorecardWorkbook.java)
does the same for the cricket scorecard.

Run it: `./mvnw test -Dtest=CreateWorkbookTest`, then open the file in Excel or LibreOffice.

### Common mistake

Creating a new style inside the loop, one per cell. A workbook holds about 64,000 styles, so a big
sheet runs out, and Excel may refuse to open the file. Create each style once and share it.

## Idea: update a workbook safely (lesson 5)

### What it is

Three rules: work on a **copy**, read the whole file into memory and close it before you write back,
and get the formulas worked out again after you change their inputs.

### Why we need it

Each rule stops a real problem. Without the copy, every test run changes a file in Git. Writing while
the file is still open can corrupt it. Without recalculation, the totals show the old numbers.

### Cricket comparison

A scorer never rubs out the official scorebook to try a "what if". They copy the card, change the
copy, and add the total again. The official book stays as it was.

### In this repository

[`UpdateWorkbookTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson05_updating/UpdateWorkbookTest.java)
copies `lesson-data.xlsx` to `target/lesson-output/lesson05-updated.xlsx`, changes Sam's score from
41 to 91, calls `evaluateAll()`, and checks that the average and Sam's grade changed while the
original file did not. The worked example does the same after "a FOUR off the next ball":
[step 6](worked-example-cricket.md#step-6-the-next-ball-change-inputs-and-work-the-formulas-out-again).

### Common mistake

Opening a file with `new FileInputStream(path)` and writing to the same path before closing it. Read
inside try-with-resources first, then write, as lesson 5 does.

## Idea: `.xls` and `.xlsx` (lesson 6)

### What it is

`.xls` is the old Excel format (Excel 97 to 2003), read by POI's HSSF classes. `.xlsx` is the modern
format, read by the XSSF classes. Both implement the same `Workbook` interface.

### Why we need it

Old company systems still send `.xls` files. Code written against `Workbook`, `Sheet`, `Row` and
`Cell` (not `XSSFWorkbook`) works for both.

### Cricket comparison

The same scoring rules work on a printed scorebook and on a scoring app. Learn the rules once, and
read either. The old book just has fewer pages: `.xls` stops at 65,536 rows.

### In this repository

[`XlsVersusXlsxTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson06_xls_vs_xlsx/XlsVersusXlsxTest.java):
`sameCodeWorksForBothFormats` writes the same sheet in both formats with one method, and
`xlsCannotGoPastRow65536` shows the old format's row limit. `ExcelUtilsTest.opensOldXlsFilesToo`
shows the helper reading `.xls`.

### Common mistake

Writing `XSSFWorkbook` everywhere, then getting an `.xls` file from another team. Declare
`Workbook` and open files with `WorkbookFactory`.

## Idea: streaming large sheets (lesson 7)

### What it is

`SXSSFWorkbook` writes `.xlsx` files while keeping only the last few rows in memory, the
**window**. Older rows go to a temporary file on disk.

### Why we need it

`XSSFWorkbook` keeps every cell in memory. 100,000 rows can need hundreds of megabytes, and a CI
machine can run out of memory.

### Cricket comparison

A live commentary feed shows the last few balls. Everything older goes into the archive. You can
still read the archive later, but you cannot change what happened in over 3 from the live screen.

### In this repository

[`StreamingWriteTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson07_streaming/StreamingWriteTest.java)
writes 100,000 rows with `new SXSSFWorkbook(100)` and shows that row 0 is gone from memory
(`getRow(0)` is `null`) once the window has moved on.

### Common mistake

Using streaming when the test needs to read back or change old rows, or work out formulas. Streaming
cannot do either. Use it only to write big files in one pass.

## Try it yourself

1. Run the four lessons: `./mvnw test -Dtest='CreateWorkbookTest,UpdateWorkbookTest,XlsVersusXlsxTest,StreamingWriteTest'`.
2. In `CreateWorkbookTest`, add a red "FAIL" style and use it for one cell. Open the file to see it.
3. In `UpdateWorkbookTest`, remove the `evaluateAll()` line and run it. Which check fails, and what
   would Excel show if it opened the file? Put the line back afterwards.

## Quiz

1. Why create styles once, outside the loop?
   <details><summary>Answer</summary>Styles belong to the workbook and there is a limit of about 64,000. One per cell runs out on a big sheet.</details>
2. Name the three rules for changing an existing workbook.
   <details><summary>Answer</summary>Work on a copy, read it fully and close it before writing back, and recalculate formulas after changing their inputs.</details>
3. Which classes read `.xls` and which read `.xlsx`?
   <details><summary>Answer</summary>HSSF for <code>.xls</code>, XSSF for <code>.xlsx</code>. <code>WorkbookFactory</code> picks one for you.</details>
4. What do you give up with `SXSSFWorkbook`?
   <details><summary>Answer</summary>Rows that left the window cannot be read or changed, and formulas are not worked out.</details>

## Summary

- Create styles once and share them.
- Never change committed test data: copy it under `target/` first.
- Close the file before you write back, and recalculate formulas.
- Code against `Workbook`, open with `WorkbookFactory`.
- Stream only for big, write-once files.

## Next

[Chapter 3: data-driven tests](03-data-driven-tests.md). Interview questions for lessons 4 to 7 are
in sections 3 and 4 of [interview-prep.md](../interview-prep.md).
