# DataDriven_UsingApachePOI

Data-driven testing in Java: read test data from Excel with Apache POI, run a Selenium test once
per row with TestNG, and write PASS or FAIL back to a workbook.

> A fuller guide (learning roadmap, interview preparation, validation report) is on its way.

## Run it

Needs Java 25 (Temurin recommended). Maven is downloaded by the wrapper.

```bash
./mvnw verify                      # Excel tests + the form test on a local practice page (Chrome, headless)
./mvnw verify -Dheadless=false     # watch the browser
./mvnw verify -Dbrowser=firefox    # or edge
./mvnw verify -Plive               # the same form test on demoqa.com
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

Results are saved to `target/test-results/TestData-results.xlsx`.

## Lessons

| # | Topic | Class |
|---|---|---|
| 1 | Open a workbook and read a cell | `lesson01_reading.ReadCellsTest` |
| 2 | Loop over rows and cells; counting traps | `lesson02_iterating.IterateRowsTest` |
| 3 | Cell types, dates and formulas | `lesson03_celltypes.CellTypesTest` |
| 4 | Create and style a workbook | `lesson04_writing.CreateWorkbookTest` |
| 5 | Update an existing workbook safely | `lesson05_updating.UpdateWorkbookTest` |
| 6 | `.xls` (HSSF) versus `.xlsx` (XSSF) | `lesson06_xls_vs_xlsx.XlsVersusXlsxTest` |
| 7 | Large files with SXSSF streaming | `lesson07_streaming.StreamingWriteTest` |
| 8 | TestNG `@DataProvider` from Excel | `lesson08_dataprovider.ExcelDataProviderTest` |
| 9 | Rows to typed records, with validation | `lesson09_mapping.RowToRecordTest` |
| 10 | The reusable `ExcelUtils` helper | `utilities.ExcelUtilsTest` |
| 11 | Data-driven Selenium form test | `testcases.RegisterStudentTest` (local), `RegisterStudentLiveTest` (demoqa.com) |

Lessons 1 to 10 need no browser. Run one lesson with `./mvnw test -Dtest=ReadCellsTest`.

Moving from the old Eclipse project? See [docs/MIGRATION.md](docs/MIGRATION.md).
