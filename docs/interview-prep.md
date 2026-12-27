# Interview preparation

Questions are grouped by topic and level. Each answer is short on purpose: say it in your own
words, then point to the lesson that shows it.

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
