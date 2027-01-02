# Interview preparation

Questions are grouped by topic and level. Each answer is short on purpose: say it in your own
words, then point to the lesson that shows it.

## How to explain this repo in an interview

**Two-minute answer**

"This is my data-driven testing repository. It started in 2021 as a small Eclipse project with one Excel
helper, one Selenium test and one workbook, and I modernized it in December 2026 into a Maven project with
eleven lessons, keeping the original example and its method names. It runs on Java 25 with the Maven
wrapper, Apache POI 6.0.1 (`poi-ooxml`), TestNG 7.12.0 on Surefire 3.7.0 through the JUnit Platform, Selenium
4.55.0 and Log4j 2.26.1. Lessons 1 to 9 teach POI itself, from reading cells to streaming 100,000 rows,
lesson 10 is the reusable `ExcelUtils` helper, and lesson 11 fills a registration form once per Excel row and
writes PASS or FAIL to a results workbook. `./mvnw verify` runs everything against a local copy of the form.
GitHub Actions runs it on Linux and Windows with Chrome, again in Firefox and Edge, and `live-site.yml` runs
the same form test on demoqa.com. It shows that I make test data safe: typed, validated, and never changed by
a test run."

**Design choices and why**

- **`excel/ExcelUtils` is `AutoCloseable` with per-object state.** Callers use try-with-resources, and
  parallel rows cannot share a sheet. The original method names stay, so the old example still reads the same.
- **Rows become typed records**: `registration/StudentRecord` for the form test, and validated records in
  `lesson09_mapping`. A test reads `student.email()`, not a column number. The cost is one more class to keep
  in step with the sheet.
- **Results go to `target/test-results/`**, never to the committed `student-data.xlsx`. A run cannot leave a
  dirty file in Git.
- **`browser/PracticeFormServer`** serves a local copy of the form with the JDK's HTTP server. CI does not
  fail because a public site changed; `-Plive` still checks demoqa.com.
- **Settings come from `-D` properties**: `config/TestDataConfig` reads `testdata.file`, `results.dir` and
  `form.url`, and `browser/DriverFactory` reads `browser` and `headless`. Other data or another browser needs
  no code change.

**One problem I solved**

- **Situation:** the original `ExcelUtils` kept the workbook, sheet and cell in `static` fields, never closed
  its streams, threw `NullPointerException` on missing cells and wrote results into the committed workbook.
- **Task:** make it safe for parallel tests and both file formats without renaming its methods.
- **Action:** I rewrote it with per-object state, `AutoCloseable`, `WorkbookFactory` for `.xls` and `.xlsx`,
  null-safe reads and header lookup, and sent results to `target/test-results`.
- **Result:** the validation report records 43 tests, 0 failures on Linux and Windows, and the form test 3 of
  3 rows in Firefox, Edge and on the live site.

**Follow-up questions to expect**

- *Why `DataFormatter` for numbers?* A phone number typed in Excel is a numeric cell; `DataFormatter` returns
  the text a person sees. [`lesson01_reading/ReadCellsTest`]
- *How would you write a very large sheet?* `SXSSFWorkbook` streams rows to disk, but you cannot go back to
  rows that left the window. [`lesson07_streaming/StreamingWriteTest`]
- *How do you skip a row without deleting it?* A run Y/N column, filtered in the data provider.
  [`lesson08_dataprovider/ExcelDataProviderTest`]
- *How do you stop real personal data getting into the sheet?* `ExcelUtilsTest` fails if a row uses a mail
  domain other than `example.com`, or if the committed result column is filled in.
- *What happens when an advert covers the submit button?* The form steps fall back to a JavaScript click and
  logs it. [`registration/RegisterStudentTest`, validation report]

**If they ask what you would improve**

- A Page Object for the registration form, with a `ThreadLocal` driver and `parallel = true` rows.
- CSV and JSON data sources with the same record, to compare formats.
- An Allure or Extent report that links each Excel row to its screenshot.

## 0. The worked example: a cricket scorecard workbook

Walk-through: [worked-example-cricket.md](learning/worked-example-cricket.md).

**Beginner**
- *Walk me through one data-driven test you wrote.* "A cricket scorecard workbook has a Batting sheet with a
  strike rate formula in every row. A data provider reads each row into a `Batter` record, and the test checks
  the formula's result against the number the scorer wrote down and against the same rule in Java. After each
  row, PASS or FAIL goes into the result column of a copy." [`lesson00_cricket_worked_example/CricketScorecardTest`]
- *Why is the strike rate also tested without a workbook?* It is a rule, not something only Excel can show. A
  plain TestNG test checks it in milliseconds, with the edge cases: 0 off 0 balls, a duck, negative runs. [`StrikeRateTest`]

**Intermediate**
- *A formula cell shows the old total after your code changed its inputs. Why?* POI writes formula text but does
  not recalculate by itself; the file keeps the old cached result. Call `evaluateAll()` before saving, or read
  with a `FormulaEvaluator`. [`aFourOffTheNextBallRecalculatesTheFormulas`]
- *What would you test at the edges of a scorecard sheet?* A batter on 0 off 0 (no `#DIV/0!`), more runs in
  boundaries than runs in total (refused by the record), overs as balls (37 balls is 6.1 overs), and a summary
  formula that reads another sheet. [`Batter`, `ScorecardWorkbook`]

## 1. Apache POI basics (lessons 1 and 2)

**Beginner**
- *What is Apache POI?* A Java library for Microsoft Office files. For Excel: HSSF reads and
  writes `.xls`, XSSF `.xlsx`, SXSSF writes large `.xlsx` by streaming.
- *What is the object model?* `Workbook` > `Sheet` > `Row` > `Cell`. Indexes start at 0, so
  cell B3 is row 2, column 1.
- *Which Maven dependency do you need?* `org.apache.poi:poi-ooxml` (it brings in `poi`).

**Intermediate**
- *`getLastRowNum()` returns 5. How many rows are there?* Up to 6: it is the index of the last
  row, not a count. `getPhysicalNumberOfRows()` counts rows that exist. Gaps make the two differ.
- *Why do you get a `NullPointerException` reading a cell?* Rows and cells nobody typed in do
  not exist; `getRow`/`getCell` return `null`. Check for null or use `MissingCellPolicy`.
- *Why does a for-each over a row skip a column?* The cell iterator visits only cells that
  exist. Loop by index up to `getLastCellNum()` to keep column positions.

**Advanced**
- *How do you write code that handles both `.xls` and `.xlsx`?* Program against the
  `org.apache.poi.ss.usermodel` interfaces and open files with `WorkbookFactory`.

## 2. Cell types, dates and formulas (lesson 3)

**Beginner**
- *How do you read a number cell as text?* `new DataFormatter().formatCellValue(cell)`, which
  returns what Excel shows (`9876500001`, not `9.876500001E9`).

**Intermediate**
- *How are dates stored?* As numbers (days since 1900) with a date format. Check
  `DateUtil.isCellDateFormatted(cell)` and read `getLocalDateTimeCellValue()`.
- *What does a formula cell return?* `getCellFormula()` gives the text, the cached result
  comes from `getCachedFormulaResultType()` and the typed getters, and `FormulaEvaluator`
  calculates it now.

**Advanced**
- *You changed an input cell and the total in the saved file is stale. Why?* POI does not
  recalculate on its own. Call `evaluateAll()` or `setForceFormulaRecalculation(true)`.
- *Which Excel functions can POI evaluate?* Most common ones; unsupported functions throw
  `NotImplementedException`. Test the formulas you rely on.

## 3. Writing and updating (lessons 4 and 5)

**Beginner**
- *How do you save a workbook?* `workbook.write(outputStream)` inside try-with-resources, then
  close the workbook.

**Intermediate**
- *Why create a cell style once?* Styles belong to the workbook and are limited (about 64,000
  in `.xlsx`). One per cell is slow and eventually fails.
- *How do you update a file safely?* Read it fully and close the input stream, change it, then
  write. Better: write to a copy, so the original survives a failed run.

**Advanced**
- *Your CI run changed the committed test data. How do you prevent it?* Copy the workbook to
  `target/` before writing results (this project), and add a test that the source result
  column is empty.

## 4. Large files (lessons 6 and 7)

**Intermediate**
- *Limits of `.xls` vs `.xlsx`?* 65,536 x 256 vs 1,048,576 x 16,384.

**Advanced**
- *Writing a million-row report runs out of memory. What do you do?* Use `SXSSFWorkbook` with a
  row window; older rows go to a temp file. You cannot go back to flushed rows, and formulas are
  not evaluated. Close the workbook to delete temp files.
- *And reading a huge file?* The user model loads everything. Use the event API (`XSSFReader`
  with a SAX handler), or convert to CSV upstream.

## 5. Data-driven testing with TestNG (lessons 8 to 10)

**Beginner**
- *What is data-driven testing?* One test, many data sets, kept outside the test logic.
- *What does `@DataProvider` return?* `Object[][]` (one inner array per run) or
  `Iterator<Object[]>`.

**Intermediate**
- *`Object[][]` or `Iterator`?* An array loads all rows first, which is simple. An iterator
  hands rows over lazily, which suits large sources.
- *How do you skip a row without deleting it?* A `run` Y/N column, filtered in the provider.
- *Why map rows to a record?* Named, typed fields; validation in one place; errors that name
  the row.

**Advanced**
- *Can rows run in parallel?* `@DataProvider(parallel = true)`, if the test has no shared
  mutable state: one `WebDriver` per thread and no static workbook fields (the original
  `ExcelUtils` had static fields and would have broken).
- *How do you report which Excel row failed?* Give the data object a `toString()` (see
  `StudentRecord`), so TestNG shows it, and write results back by row number.

## 6. Selenium data-driven flow (lesson 11)

**Beginner**
- *Why no `System.setProperty("webdriver.chrome.driver", ...)`?* Selenium Manager (since 4.6)
  finds or downloads the driver.

**Intermediate**
- *Why open the page fresh for each row?* Elements found before a page change go stale, and
  dialogs left open block the next row. Independent rows are easier to debug and parallelise.
- *Implicit or explicit wait?* Explicit (`WebDriverWait` with `ExpectedConditions`) for the
  condition you need. Mixing both makes timeouts add up unpredictably.
- *Why soft assertions here?* One run checks five submitted values and reports every
  difference, not only the first.

**Advanced**
- *An advert covers the submit button on the live site. Options?* Remove the overlay with
  JavaScript, close it if present, or fall back to a JavaScript click when the normal click is
  intercepted. Prefer the normal click: a covered button may be a real bug.
- *How do you keep UI tests reliable in CI?* Run against a local or containerised copy of the
  app by default, keep public sites in a separate, non-blocking job (this project's
  `live-site.yml`).

## Real enterprise scenarios

1. *Business analysts own a workbook of 300 premium-calculation cases.* Validate the sheet in a
   fast unit test (headers, types, required fields), then feed an API or calculation test.
   Keep the workbook in Git but review changes with a CSV export in the pull request.
2. *Test data contains customer names copied from production.* Stop. Replace with synthetic
   data (reserved domains like `example.com`) and add a check that rejects real domains.
3. *Two teams edit the same workbook and changes get lost.* Split into one sheet or file per
   team, or move to CSV/JSON that Git can merge.

## Common mistakes

- Reading numbers with `getStringCellValue()`.
- Static workbook fields in a helper (breaks parallel runs).
- Never closing streams (locked files on Windows).
- Writing results into the input file.
- Hard-coded Windows paths (`src\\testData\\`).
- Finding elements once before a loop that changes the page.
- `findElement` to check that something is absent (it throws instead of returning false).

## Frequently asked

- *Is POI free for commercial use?* Yes, Apache License 2.0.
- *Does POI need Excel installed?* No.
- *Can POI run macros?* No. It can keep them in `.xlsm` files but not execute them.

## Official documentation

- Apache POI spreadsheet quick guide: https://poi.apache.org/components/spreadsheet/quick-guide.html
- Apache POI how-to (SXSSF, event API): https://poi.apache.org/components/spreadsheet/how-to.html
- TestNG documentation: https://testng.org/
- Selenium waits: https://www.selenium.dev/documentation/webdriver/waits/
- Selenium Manager: https://www.selenium.dev/documentation/selenium_manager/
