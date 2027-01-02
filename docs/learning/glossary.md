# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons
where they help.

| Word | What it means |
| --- | --- |
| **Apache POI** | A free Java library that reads and writes Microsoft Office files. This repository uses its Excel part. |
| **Arrange, act, assert** | The three parts of a test: set things up, do the action, check the result. |
| **Assertion** | The line that checks a result, such as `assertEquals(score, "CHE 182/3")`. If it is wrong, the test fails. |
| **`AutoCloseable`** | A Java class that can be used in try-with-resources, so it is closed even when something fails. `ExcelUtils` is one. |
| **Cached result** | The last result of a formula, saved in the file next to the formula. Excel shows it when it opens the file. It can be out of date. |
| **Cell** | One box in a sheet, such as C2. POI counts its column from 0, so column C is 2. |
| **`CellType`** | What a cell holds: `STRING` (text), `NUMERIC`, `BOOLEAN`, `FORMULA`, `BLANK` or `ERROR`. A date is `NUMERIC`. |
| **CI (continuous integration)** | A server that builds and tests the code on every change. Here it is GitHub Actions. |
| **Data-driven test** | One test method that runs once per row of data, like a bowling machine working through a list of deliveries. |
| **Data provider** | A TestNG method marked `@DataProvider` that returns the rows for a data-driven test. |
| **`DataFormatter`** | A POI class that gives a cell's value as the text Excel shows, whatever its type. |
| **Economy rate** | In cricket, runs a bowler gives away per over (6 balls). 35 runs off 42 balls is 5.00. |
| **Explicit wait** | A wait for one condition, such as "the dialog is visible", checked again and again until it is true or time runs out. |
| **Formula** | A calculation in a cell, such as `=ROUND(C5*100/D5,1)`. POI writes the text; an evaluator works out the result. |
| **`FormulaEvaluator`** | The POI object that works formulas out. `evaluateAll()` works out every formula in the workbook. |
| **Header row** | The first row of a sheet, with the column names. Reading by header name survives a column being moved. |
| **Headless** | A browser running with no window on screen. Faster, and what CI uses. |
| **HSSF, XSSF, SXSSF** | POI's class families: HSSF for old `.xls`, XSSF for `.xlsx`, SXSSF for writing very large `.xlsx` files. |
| **Index (0-based)** | A position counted from 0. POI's row 0 is Excel's row 1. |
| **Maven** | The build tool: downloads libraries and runs the tests. `./mvnw` is its wrapper. |
| **Missing cell** | A cell nobody typed in. It does not exist in the file, so `getCell` returns `null`. |
| **`MissingCellPolicy`** | A setting that says what `getCell` returns for a missing cell, for example a blank cell instead of `null`. |
| **Over** | Six legal balls by one bowler. 7.2 overs means 7 overs and 2 balls, which is 44 balls. |
| **Record (Java)** | A short Java class that just holds values, such as `Batter` or `StudentRecord`. Its constructor can check them. |
| **Regression** | Something that used to work and is now broken. Tests that run on every change catch them. |
| **Row** | One line of a sheet. POI counts rows from 0. |
| **Run column** | A `run` column with Y or N, so a test case can be switched off without deleting it. |
| **Selenium WebDriver** | The library that lets Java code control a browser. Used in lesson 11. |
| **Sheet** | One tab of a workbook, such as Batting or STUDENT_DATA. Get it by name, not position. |
| **Soft assertion** | An assertion that records a failure and carries on, so one test reports every wrong value. TestNG's is `SoftAssert`. |
| **Streaming** | Writing a big file while keeping only the last few rows in memory (the window). `SXSSFWorkbook` does it. |
| **Strike rate** | In cricket, runs scored per 100 balls faced, to one decimal. 64 off 58 is 110.3. |
| **Style (cell style)** | How a cell looks: bold, colour, number or date format. Create each style once and share it. |
| **Surefire** | The Maven plugin that runs the tests and writes reports to `target/surefire-reports`. |
| **`target/`** | The folder Maven writes to. Everything the tests write goes here, so it is never committed. |
| **Test case** | One check written down: what to do, and what should happen. |
| **Test data** | The values a test uses, such as the batters in the scorecard. Made-up people, never real passwords. |
| **TestNG** | The Java test framework here: it finds `@Test` methods, runs them once per data provider row and writes the report. |
| **Try-with-resources** | Java's `try (...) { }` form that closes a file or workbook at the end, even after an error. |
| **Workbook** | A whole Excel file. It holds sheets. |
| **`WorkbookFactory`** | The POI class that opens a file and picks HSSF or XSSF by looking inside it. |
