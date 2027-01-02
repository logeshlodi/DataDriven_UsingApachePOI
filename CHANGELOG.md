# Changelog

All notable changes to this learning project. Dates are YYYY-MM-DD.
Details and the reasons behind each change are in [docs/validation-report.md](docs/validation-report.md)
and [docs/migration-notes.md](docs/migration-notes.md).

## [Unreleased]

### Beginner kit (January 2027)

- The same layout as in the other learning repositories:
  - `docs/learning/`: [start here](docs/learning/start-here.md), a [learning order](docs/learning/README.md)
    with Read, Run, Try and Check for each step, chapters 0 to 4 in plain English with a cricket comparison for
    every idea, a [chapter template](docs/learning/chapter-template.md) and a [glossary](docs/learning/glossary.md);
  - a worked example on a cricket scorecard workbook, [walk-through](docs/learning/worked-example-cricket.md):
    `lesson00_cricket_worked_example` builds the workbook by code (Batting, Bowling and Summary sheets, a strike
    rate formula column), reads it into two data providers, checks the formulas, recalculates after the next ball
    and writes PASS or FAIL into the result column of a copy. 19 new tests; no browser, no web site. Teams and
    players are made up. It is also the first test in `suites/lessons.xml`;
  - [cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, and an
    [enhancement plan](docs/enhancement-plan.md).
- CI: new `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml` (CodeQL for
  Java and the workflows, gitleaks on each change's commits, dependency review), and a test summary on every test
  job's page.
- README: `./mvnw verify` now reports 63 tests, not 44.

### Interview notes (December 29, 2026)

- `docs/interview-prep.md`: new first section, "How to explain this repo in an interview" (two-minute
  answer, design choices, one problem solved, follow-up questions, what I would improve); the README's
  More list links it.
- README: `./mvnw verify` now reports 44 tests, not 43, since the restored example.

### Restored from the old version (2026-12-28)

- `registration.RegisterStudentExample`: the original example as a plain `main` program (cells
  read by column number in a loop, JavaScript click on the gender radio button, scroll to the
  bottom, PASS/FAIL written to column G), next to the TestNG version. `RegisterStudentExampleTest`
  runs it on the local practice page in CI (now 44 tests), and `suites/lessons.xml` lists it.

### Changed: shared naming convention (2026-12-27)

Folders, classes, variables and files now follow the naming convention shared by all the
learning repos. No test, URL, locator, assertion, checked message or workbook content changed,
and CI runs the same 43 tests.

- Maven coordinates `DataDriven_UsingApachePOI:DataDriven_UsingApachePOI` are now
  `io.github.logeshlodi:learn-apache-poi-excel`.
- Every package moved under `io.github.logeshlodi.apachepoi`. The `lessonNN_` packages keep their
  names; `utilities` became `excel` (`ExcelUtils`, `ExcelUtilsTest`) and `config`
  (`Constants` renamed to `TestDataConfig`), `support` became `browser`, and `testcases` became
  `registration` (`Student` renamed to `StudentRecord`).
- Test data: `src/test/resources/testData/TestData.xlsx` is now
  `src/test/resources/test-data/student-data.xlsx`, and `LessonData.xlsx` is now
  `test-data/lesson-data.xlsx` (same sheets and cells). Results workbooks are now
  `target/test-results/student-data-results.xlsx` and `student-data-live-results.xlsx`.
- `testng.xml` moved to `suites/lessons.xml`.
- Docs are lowercase kebab-case: `docs/learning-roadmap.md`, `interview-prep.md`,
  `enterprise-notes.md`, `setup-and-troubleshooting.md`, `migration-notes.md` (was `MIGRATION.md`)
  and `validation-report.md`.
- Unclear variables got descriptive names (`s` -> `currentSheet`, `in`/`out` -> `inputStream`/
  `outputStream`, `a`/`b` -> `firstOperand`/`secondOperand`, `js` -> `jsExecutor`, `xls` -> `xlsFile`
  and others).
- Migration: update imports to the new packages, use `TestDataConfig` instead of `Constants`, and
  point `-Dtestdata.file` at the new path if you passed the old one.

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
