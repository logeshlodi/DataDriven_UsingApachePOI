# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with this repository on it helps, see [Setup](../setup-and-troubleshooting.md).
- **By the end you can:** explain what testing, test data and Apache POI are, and run your first test

## The big picture

```mermaid
flowchart LR
  X[Excel workbook<br/>test data] -->|Apache POI reads it| T[Your test code in Java]
  T -->|TestNG runs it once per row| C{Pass or fail?}
  C -->|Apache POI writes it| R[Results workbook<br/>under target/]
  C --> REP[Test report]
```

The test data lives in an Excel file. Apache POI lets Java read it. TestNG runs the test once for
every row, and the result goes into a copy of the workbook and into a report.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`lesson01_reading/ReadCellsTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson01_reading/ReadCellsTest.java):
it opens a workbook and checks that the first student is called Asha.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person types and clicks and checks by eye. In automated testing a program does
the steps and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in minutes, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking (Hawk-Eye) follows every ball the same way, every time, all day. A commentator's eye
is better at noticing something new and odd. Teams use both, and so do testers: automation for the
repeated checks, people for exploring.

### In this repository

This whole repository is automated tests. `./mvnw verify` runs all of them. The
[cricket worked example](worked-example-cricket.md) shows the same checks done by hand in Excel
first, then by a test.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: test data and data-driven testing

### What it is

**Test data** is the set of values a test uses: names, numbers, expected results. A
**data-driven test** is one test method that runs once for every row of data, and reports each row
on its own.

### Why we need it

Without it, you copy the same test ten times and change one value in each copy. With it, a new case
is one new row in a sheet. People who do not write code can add cases too.

### Cricket comparison

A bowling machine in the nets. The coach loads a list of deliveries (short, full, yorker) and the
machine bowls each one the same way. The batter's technique is the test; the list of deliveries is
the test data.

### In this repository

[`src/test/resources/test-data/lesson-data.xlsx`](../../src/test/resources/test-data/lesson-data.xlsx)
has a Calculator sheet with one test case per row.
[`ExcelDataProviderTest`](../../src/test/java/io/github/logeshlodi/apachepoi/lesson08_dataprovider/ExcelDataProviderTest.java)
runs one test per row: `./mvnw test -Dtest=ExcelDataProviderTest`.

### Common mistake

Putting real people's names, emails or passwords in test data. Use made-up people and the
`example.com` domain, as [CONTRIBUTING.md](../../CONTRIBUTING.md) says.

## Idea: a workbook, a sheet, a row and a cell

### What it is

An Excel file is a **workbook**. It holds **sheets** (the tabs at the bottom). A sheet holds
**rows**, and a row holds **cells**. Cell `C2` is column C, row 2.

### Why we need it

Apache POI uses exactly these four words as Java types: `Workbook`, `Sheet`, `Row` and `Cell`. Once
you know the picture, the code reads like a sentence.

### Cricket comparison

A scorebook. The book is the workbook. Each innings has its own page, the sheet. Each batter has a
line, the row. Each box on that line (runs, balls, fours) is a cell.

### In this repository

`ReadCellsTest.openAnXlsxFileAndReadACell` goes down the four levels: workbook, then
`getSheet("STUDENT_DATA")`, then `getRow(1)`, then `getCell(0)`.

### Common mistake

Counting from 1. POI counts from 0: row 0 is Excel's row 1, and column 0 is column A. So Excel cell
`C2` is `getRow(1).getCell(2)`.

## Idea: Apache POI

### What it is

Apache POI is a free Java library that opens, reads, changes and saves Microsoft Office files. This
repository uses its Excel part: `.xlsx` files (the modern format) and old `.xls` files.

### Why we need it

Java cannot read an Excel file by itself: an `.xlsx` file is a zip of XML files. POI hides all of
that and gives you sheets, rows and cells.

### Cricket comparison

A scorer who can read any scorebook, old or new, and copy the numbers out for you. You ask "what
did batter 4 score?" and get an answer, without learning how the book was printed.

### In this repository

[`pom.xml`](../../pom.xml) brings in `poi-ooxml`. The shared helper
[`excel/ExcelUtils.java`](../../src/main/java/io/github/logeshlodi/apachepoi/excel/ExcelUtils.java)
wraps the POI calls a test needs most.

### Common mistake

Asking POI for text from a number cell. `getStringCellValue()` on a number throws an exception. Use
`DataFormatter`, which gives the text Excel shows. Lesson 1 shows both.

## Idea: Java, Maven and TestNG

### What it is

- **Java** is the programming language the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.
- **TestNG** is the test framework: it finds methods marked `@Test`, runs them, feeds them rows from
  a data provider and writes the report.

### Why we need it

POI only reads and writes files. You still need a language to write steps in, a tool to build and
run them, and a framework to say which code is a test and whether it passed.

### Cricket comparison

POI is the bat. Java is the player's skill, Maven is the kit bag that brings everything to the
ground, and TestNG is the umpire who decides whether each ball was out or not out.

### In this repository

[`pom.xml`](../../pom.xml) lists every library and its version. The reports land in
`target/surefire-reports` after any `./mvnw test`.

### Common mistake

Installing Maven by hand and getting a different version. Use `./mvnw` (`mvnw.cmd` on Windows):
everyone then builds with the same Maven.

## Try it yourself

1. Run `./mvnw test -Dtest=ReadCellsTest` and count how many tests ran.
2. Open `src/test/resources/test-data/student-data.xlsx` in Excel or LibreOffice. Find cell A2. Now
   find the same value in `ReadCellsTest.java`.
3. Change `"Asha"` in `ReadCellsTest` to another name, run the test again, and read the failure
   message. Put it back afterwards.

## Quiz

1. What are the four levels of an Excel file in POI?
   <details><summary>Answer</summary>Workbook, sheet, row, cell.</details>
2. Which POI call reads Excel cell B3?
   <details><summary>Answer</summary><code>sheet.getRow(2).getCell(1)</code>. Rows and columns both count from 0.</details>
3. What is a data-driven test?
   <details><summary>Answer</summary>One test method that runs once for every row of test data, with one result per row.</details>
4. Why use `./mvnw` and not your own Maven?
   <details><summary>Answer</summary>The wrapper downloads the Maven version the project was built with, so everyone gets the same build.</details>

## Summary

- Testing compares what happens with what should happen.
- Test data in a sheet lets one test run many cases.
- Workbook, sheet, row, cell; every index starts at 0.
- Apache POI lets Java read and write Excel files.
- `./mvnw` builds and runs everything.

## Next

[Worked example: the cricket scorecard workbook](worked-example-cricket.md), then
[Chapter 1: reading](01-reading.md).
