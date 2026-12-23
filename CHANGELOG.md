# Changelog

All notable changes to this learning project. Dates are YYYY-MM-DD.
Details and the reasons behind each change are in [docs/VALIDATION-REPORT.md](docs/VALIDATION-REPORT.md)
and [docs/MIGRATION.md](docs/MIGRATION.md).

## [2.0.0] - 2026-12-23

### Added
- MIT licence (PR #3).
- Docs (PR #3): full README, learning roadmap with exercises, interview prep, enterprise notes,
  setup and troubleshooting, validation report; security policy, contributing guide, issue and
  pull request templates.
- Lessons 1 to 9 (PR #2): reading, iterating, cell types, writing, updating, `.xls` vs `.xlsx`,
  streaming, data providers, mapping rows to records; `LessonData.xlsx`; `testng.xml`.
- `ExcelUtilsTest`, `RegisterStudentLiveTest`, `Student`, `DriverFactory`, `PracticeFormServer`
  and a local practice form (PR #1).
- CI on Linux and Windows with Chrome, Firefox and Edge; live-site workflow; Dependabot;
  dependency review (PR #1).

### Changed
- Eclipse project in `DataDriven_UsingApachePOI/` became a Maven project at the repository root
  (PR #1).
- Java 15 to 25; Apache POI 5.2.3 to 6.0.1; Selenium 4.19.1 to 4.55.0; TestNG 7.12.0 added;
  Log4j 2.26.1 (PR #1).
- `ExcelUtils` keeps its method names but no longer shares static state, closes files, handles
  missing cells, opens `.xls` too and can look up columns by header (PR #1).
- `RegisterStudentTest` became a TestNG data-driven test that writes results to
  `target/test-results` (PR #1).
- Test data now holds fictional people with `gender` and `result` columns (PR #1).

### Removed
- Eclipse metadata with absolute `D:` jar paths; the missing ad-blocker extension; commented-out
  Log4j 1 and driver-path code (PR #1).

## [1.0.0] - 2021-11-28 (last updated 2024-04-17)

- Eclipse project: `ExcelUtils`, `Constants`, `RegisterStudentTest` on demoqa.com, `TestData.xlsx`.
