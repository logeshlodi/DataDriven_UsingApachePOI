# Enterprise notes

## Why teams keep test data in Excel

- Business analysts and manual testers can read and edit it without touching code.
- One test method covers many cases, so adding a case is a new row, not new code.
- It works well for stable, table-shaped data: form inputs, calculation cases, mapping tables.

## When not to use it

- **Version control.** `.xlsx` is a zip of XML; Git cannot show a readable diff, and two
  people changing the same file cannot merge. CSV, JSON or YAML diff and merge cleanly.
- **Large or generated data.** Builders or factories in code (or a test database) scale better
  and stay type-safe.
- **Secrets.** Never put passwords, tokens or real customer data in a workbook. Use a secrets
  manager or CI secrets and reference them by name.
- **Unit tests.** For logic tests, TestNG `@DataProvider` or JUnit `@ParameterizedTest` with
  data in the code is faster and easier to read.

| | Advantages | Disadvantages |
|---|---|---|
| Excel | Non-developers can edit; rich types (dates, formulas) | Binary in Git; heavier library; hidden formatting surprises |
| CSV | Plain text, tiny, diffable | No types, no sheets, quoting rules |
| JSON / YAML | Nested data, diffable, typed with Jackson | Harder for non-developers |
| Database | Shared, queryable, realistic | Setup, state between tests |

## Design choices in this project

| Choice | Why | Trade-off |
|---|---|---|
| `ExcelUtils` instances, not static state | Safe for parallel tests and several workbooks at once | Callers must close it (try-with-resources) |
| Column lookup by header | Moving a column in Excel does not break tests | Header names become a contract |
| Results to a copy in `target/` | Test runs never change committed files; CI keeps the result as an artifact | The result is not in the source workbook; copy it if a person needs it there |
| Rows to records at the edge | Typed, validated data in the test; errors name the row | A little mapping code per sheet |
| Local practice page by default, live site opt-in | Fast, reliable CI; still proves the live flow weekly | The local page can drift from the real one |
| `DriverFactory` with system properties | One switch for browser and headless mode | Not a full grid/cloud abstraction yet |
| Selenium Manager instead of driver paths | Works on any machine with no setup | Needs internet the first time (or a cached driver) |

## Scalability

- Read a workbook once per class (in the data provider), not once per row.
- Over about 50,000 rows, write with `SXSSFWorkbook` (lesson 7) and read with the event model
  (`XSSFReader`), which streams instead of loading the whole file.
- With `@DataProvider(parallel = true)`, every thread needs its own `WebDriver`
  (a `ThreadLocal` in `DriverFactory`), and results should be collected and written once at
  the end, because POI workbooks are not thread-safe.

## Maintainability

- Keep one sheet per test purpose, with a header row and no merged cells in data areas.
- Add a `run` column (lesson 8) rather than deleting rows, and an `expected` column for
  negative cases.
- Validate the sheet in a fast, browser-free test (see
  `ExcelUtilsTest.committedTestDataHasTheColumnsTheFormTestNeeds`) so a bad edit fails in
  seconds, not halfway through a UI run.

## Performance

- `WorkbookFactory.create(file, null, true)` opens read-only and avoids copying the file.
- Create cell styles once per workbook; a style per cell is slow and hits the 64,000 limit.
- `autoSizeColumn` measures text with AWT fonts and is slow on large sheets; set widths.

## Security

- Apache POI parses untrusted input. Keep it current (Dependabot does this here); older
  versions had XML entity and zip-bomb issues. POI limits zip expansion by default; do not
  lower `ZipSecureFile.setMinInflateRatio` for files you did not create.
- Workbooks can contain macros and external links. POI does not run macros, but a person
  opening a downloaded result file might, so never put results where untrusted people can
  replace them.
- Keep personal data out of test data: this project uses fictional people on the reserved
  `example.com` domain, and a test checks that.
