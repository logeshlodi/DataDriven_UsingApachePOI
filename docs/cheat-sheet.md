# Apache POI and TestNG cheat sheet

One page of the commands and code this repository uses. On Windows use `mvnw.cmd` instead of `./mvnw`.
New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw verify                                          # everything: compile, every test, reports
./mvnw verify -Dexcluded.groups=live,browser           # only the tests that need no browser
./mvnw test -Dtest=CellTypesTest                       # one class
./mvnw test -Dtest=CellTypesTest#datesAreNumbersWithADateFormat   # one method
./mvnw test -Dtest='ReadCellsTest,IterateRowsTest,CellTypesTest'  # several classes (step 1)
./mvnw test -Dtest='io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example.**'   # the worked example
./mvnw test -Dtest=RegisterStudentTest -Dheadless=false   # watch the browser
./mvnw test -Dtest=RegisterStudentTest -Dbrowser=firefox  # or edge
./mvnw verify -Plive                                   # the form test on the real demoqa.com
./mvnw verify -Dtestdata.file=path/to/MyData.xlsx      # other test data
```

## Open and read

```java
try (Workbook workbook = WorkbookFactory.create(path.toFile(), null, true)) {   // true = read-only
    Sheet sheet = workbook.getSheet("Batting");        // by name, not getSheetAt(0)
    Row row = sheet.getRow(4);                         // Excel row 5 (0-based)
    Cell cell = row.getCell(6);                        // column G (0-based)
    String shown = new DataFormatter().formatCellValue(cell);   // the text Excel shows
}
sheet.getLastRowNum();            // INDEX of the last row (header + 5 rows gives 5)
sheet.getPhysicalNumberOfRows();  // rows that exist (6 here)
row.getLastCellNum();             // one PAST the last cell
row.getCell(5, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);   // blank, not null
```

## Cell types, dates and formulas

```java
switch (cell.getCellType()) { case STRING, NUMERIC, BOOLEAN, FORMULA, BLANK, ERROR -> ... }
DateUtil.isCellDateFormatted(cell); cell.getLocalDateTimeCellValue().toLocalDate();
cell.getCellFormula();            // "IF(D5=0,0,ROUND(C5*100/D5,1))"
cell.getNumericCellValue();       // the cached result, 110.3
FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
new DataFormatter().formatCellValue(cell, evaluator);   // worked out now
evaluator.evaluateAll();          // every formula, before you save
```

## Create, style and save

```java
try (Workbook workbook = new XSSFWorkbook()) {         // HSSFWorkbook for .xls
    CellStyle oneDecimal = workbook.createCellStyle(); // create ONCE, share it
    oneDecimal.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("0.0"));
    Sheet sheet = workbook.createSheet("Batting");
    Row row = sheet.createRow(1);
    row.createCell(0).setCellValue("Rohan Iyer");
    row.createCell(6).setCellFormula("ROUND(C2*100/D2,1)");   // no "=" in front
    row.getCell(6).setCellStyle(oneDecimal);
    sheet.createFreezePane(0, 1);                      // keep the header visible
    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
    try (OutputStream out = Files.newOutputStream(Path.of("target/out.xlsx"))) { workbook.write(out); }
}
try (SXSSFWorkbook big = new SXSSFWorkbook(100)) { ... }   // 100 rows in memory, for huge files
```

## The ExcelUtils helper

```java
try (ExcelUtils excel = new ExcelUtils()) {
    excel.setExcelFile("target/test-data/cricket-scorecard.xlsx", "Batting");
    excel.getCellData(4, 6);              // by row and column number
    excel.getCellData(4, "strikeRate");   // by header name
    excel.getRowCountInSheet();           // rows below the header
    excel.getHeaders(); excel.getRowData(4); excel.readAllRows();
    excel.setCellValue(4, "result", "PASS", resultsFile.toString());   // writes AND saves
}
```

## TestNG

```java
@DataProvider(name = "batters")
public static Object[][] batters() { return new Object[][] {{batter1}, {batter2}}; }
@DataProvider(name = "bowlers")
public static Iterator<Object[]> bowlers() { ... }    // lazy, one row at a time
@Test(dataProvider = "batters") public void strikeRate(Batter batter) { ... }
@BeforeClass(alwaysRun = true) @AfterMethod(alwaysRun = true) @AfterClass(alwaysRun = true)
@Test(groups = "browser") @Test(dependsOnMethods = "strikeRate", alwaysRun = true)
assertEquals(actual, expected, "message");            // TestNG: actual first
expectThrows(IllegalArgumentException.class, () -> StrikeRate.of(-1, 10));
SoftAssert softly = new SoftAssert(); softly.assertEquals(a, b, "name"); softly.assertAll();
```

## Where things are

| Looking for | Path |
| --- | --- |
| Committed test data | `src/test/resources/test-data/` (`student-data.xlsx`, `lesson-data.xlsx`) |
| The worked example's workbook | `target/test-data/cricket-scorecard.xlsx` (built by the tests) |
| Results workbooks | `target/test-results/` |
| Files the lessons write | `target/lesson-output/` |
| The local practice form | `src/test/resources/practice-pages/student-registration.html` |
| Paths and settings | `src/main/java/io/github/logeshlodi/apachepoi/config/TestDataConfig.java` |
| Reports | `target/surefire-reports/` |
