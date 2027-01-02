# Learning roadmap

Work through the lessons in order. For each one: read the class top to bottom, run it, then do
the exercise. Every exercise can be checked by running `./mvnw verify`.

Brand new to testing? Do the [beginner kit](learning/start-here.md) first: [chapter 0](learning/00-start-from-zero.md)
and the [cricket scorecard worked example](learning/worked-example-cricket.md) (`lesson00_cricket_worked_example`).
Each stage below has a plain-English chapter in [docs/learning](learning/README.md).

Prerequisites: Java basics (classes, collections, exceptions, try-with-resources) and enough
TestNG to read `@Test`. Lesson 11 also expects basic Selenium (locators, `findElement`, waits).

## Stage 1: reading (lessons 1 to 3)

| Lesson | Run | Exercise |
|---|---|---|
| 1. Reading | `./mvnw test -Dtest=ReadCellsTest` | Read Vikram's email from `student-data.xlsx` by row and column number, then by header with `ExcelUtils.getCellData(row, "email")`. |
| 2. Iterating | `./mvnw test -Dtest=IterateRowsTest` | Print every operation in the Calculator sheet with an index loop instead of for-each. Why does an index loop see empty cells? |
| 3. Cell types | `./mvnw test -Dtest=CellTypesTest` | Add a case to `describe` that prints a formula's text as well as its result. |

Checkpoint: explain why `getStringCellValue()` fails on the mobile column and what
`DataFormatter` does instead.

## Stage 2: writing (lessons 4 to 7)

| Lesson | Run | Exercise |
|---|---|---|
| 4. Writing | `./mvnw test -Dtest=CreateWorkbookTest` | Add a red "FAIL" style and use it for a cell. Open `target/lesson-output/lesson04-report.xlsx` in Excel or LibreOffice. |
| 5. Updating | `./mvnw test -Dtest=UpdateWorkbookTest` | Remove `evaluateAll()` and see which assertion fails. What would Excel show when it opens the file? |
| 6. Formats | `./mvnw test -Dtest=XlsVersusXlsxTest` | Find the maximum number of columns in each format with `getSpreadsheetVersion()`. |
| 7. Streaming | `./mvnw test -Dtest=StreamingWriteTest` | Change the window from 100 to 1 and to 10,000. Try reading row 50 after writing row 200. |

Checkpoint: name two ways a test run can corrupt or change committed test data, and how this
project prevents both.

## Stage 3: data-driven tests (lessons 8 to 10)

| Lesson | Run | Exercise |
|---|---|---|
| 8. DataProvider | `./mvnw test -Dtest=ExcelDataProviderTest` | Add a `modulo` operation to the sheet and to `Calculator`. Switch a row off with `run = N`. |
| 9. Mapping | `./mvnw test -Dtest=RowToRecordTest` | Add a `remarks` field to `ExamResult` and make an empty remark an empty `Optional`. |
| 10. Helper | `./mvnw test -Dtest=ExcelUtilsTest` | Add `getColumnData(String header)` to `ExcelUtils` that returns one column as a list, with a test. |

Checkpoint: explain the difference between an `Object[][]` and an `Iterator<Object[]>` data
provider, and when `parallel = true` is safe.

## Stage 4: Selenium (lesson 11)

| Run | Exercise |
|---|---|
| `./mvnw test -Dtest=RegisterStudentTest -Dheadless=false` | Add a fourth student to `student-data.xlsx` and watch the extra run. |
| `./mvnw verify -Plive` | Compare the local and live runs. Why does the live run log a JavaScript click? |
| `./mvnw test -Dtest=RegisterStudentTest -Dbrowser=firefox` | Add an `expected` column (PASS/FAIL) and a row with a 9-digit mobile number that should be rejected. |

Checkpoint: list the four bugs in the original `RegisterStudentTest` (see the validation
report) and how each one would show up on a real project.

## After this repository

- Practise the same pattern with CSV (OpenCSV) and JSON (Jackson) data.
- Learn the Page Object Model and move the form steps into a page class.
- Run the form test on Selenium Grid in Docker with parallel data provider rows.
