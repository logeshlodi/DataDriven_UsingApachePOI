# learn-apache-poi-excel

[![Build and test](https://github.com/logeshlodi/learn-apache-poi-excel/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/logeshlodi/learn-apache-poi-excel/actions/workflows/ci.yml)
[![Live site](https://github.com/logeshlodi/learn-apache-poi-excel/actions/workflows/live-site.yml/badge.svg)](https://github.com/logeshlodi/learn-apache-poi-excel/actions/workflows/live-site.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Apache POI 6](https://img.shields.io/badge/Apache%20POI-6.0.1-green)
![Selenium 4](https://img.shields.io/badge/Selenium-4.55.0-green)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Data-driven testing in Java: read test data from Excel with Apache POI, run a test once per row
with TestNG, drive a web form with Selenium, and write PASS or FAIL back to a workbook.

It started in 2021 as a small Eclipse project (one helper, one Selenium test, one workbook) and
was modernized in 2026 into a Maven project with eleven lessons, without losing the original
example or its method names.

## New here? Start with the beginner kit

Never tested software, or never written Java? Go to **[Start here](docs/learning/start-here.md)**. It
picks a path for you (school student, fresher, manual tester, automation engineer) and tells you what
to skip for now.

| You want | Read |
| --- | --- |
| The order to learn in, step by step | [Learning order](docs/learning/README.md): Read, Run, Try and Check for each step |
| Your first real test, explained slowly | [Worked example: a cricket scorecard workbook](docs/learning/worked-example-cricket.md) |
| Plain-English chapters with cricket comparisons | [Chapter 0: start from zero](docs/learning/00-start-from-zero.md) to [Chapter 4](docs/learning/04-selenium-form.md) |
| Commands and code on one page | [Cheat sheet](docs/cheat-sheet.md) |
| Any word you do not know | [Glossary](docs/learning/glossary.md) |
| How the parts fit together | [Architecture](docs/architecture.md), with three diagrams |
| What to improve next | [Enhancement plan](docs/enhancement-plan.md) |

## Learning objectives

After the lessons you will be able to:

- Open `.xlsx` and `.xls` files and read any cell, including numbers, dates, booleans and formulas.
- Avoid the classic traps: 0-based indexes, `getLastRowNum()` vs row counts, missing cells,
  numbers read as text.
- Create, style and update workbooks without corrupting them or the committed test data.
- Write sheets with 100,000+ rows using streaming.
- Feed TestNG tests from Excel with `@DataProvider`, and map rows to typed, validated objects.
- Build a data-driven Selenium test that is reliable locally, in CI and against a live site.
- Explain the design choices in an interview, with their trade-offs.

## Quick start

Prerequisites: JDK 25 (Temurin recommended) and Git. Maven is not needed: the wrapper downloads it.
For lesson 11 you need Chrome, Firefox or Edge; Selenium Manager downloads the matching driver.

```bash
git clone https://github.com/logeshlodi/learn-apache-poi-excel.git
cd learn-apache-poi-excel
./mvnw verify            # Windows: mvnw.cmd verify
```

Expect `Tests run: 63, Failures: 0`. Reports are in `target/surefire-reports/`, and the
results workbook is `target/test-results/student-data-results.xlsx`.

## Lessons, in learning order

| # | Topic | Class | What it teaches |
|---|---|---|---|
| 0 | Worked example | `lesson00_cricket_worked_example.CricketScorecardTest`, `StrikeRateTest` | A cricket scorecard workbook built by code: formulas and their saved results, two data providers, recalculation, PASS or FAIL in a copy ([walk-through](docs/learning/worked-example-cricket.md)) |
| 1 | Reading | `lesson01_reading.ReadCellsTest` | Workbook > Sheet > Row > Cell, 0-based indexes, `WorkbookFactory`, why numbers need `DataFormatter` |
| 2 | Iterating | `lesson02_iterating.IterateRowsTest` | for-each loops, `getLastRowNum()` vs `getPhysicalNumberOfRows()`, skipped empty cells, `MissingCellPolicy` |
| 3 | Cell types | `lesson03_celltypes.CellTypesTest` | A `CellType` switch, dates, cached vs calculated formulas, errors and blanks |
| 4 | Writing | `lesson04_writing.CreateWorkbookTest` | New workbooks, shared styles, number and date formats, merged cells, freeze panes |
| 5 | Updating | `lesson05_updating.UpdateWorkbookTest` | Work on a copy, close before writing back, formula recalculation |
| 6 | Formats | `lesson06_xls_vs_xlsx.XlsVersusXlsxTest` | HSSF vs XSSF, one interface for both, size limits |
| 7 | Streaming | `lesson07_streaming.StreamingWriteTest` | `SXSSFWorkbook` for large files and what it gives up |
| 8 | DataProvider | `lesson08_dataprovider.ExcelDataProviderTest` | `Object[][]` and `Iterator` providers, a run Y/N column, parallel rows |
| 9 | Mapping | `lesson09_mapping.RowToRecordTest` | Rows to Java records with validation |
| 10 | The helper | `excel.ExcelUtilsTest` | The reusable `ExcelUtils` class the tests use |
| 11 | Selenium | `registration.RegisterStudentTest`, `RegisterStudentLiveTest`, `RegisterStudentExample` | The original example: one form submission per Excel row, results written back; `RegisterStudentExample` is the same flow as the original plain `main` program (run it as a Java application) |

Each lesson is a short TestNG class with comments that explain the why. Read the class, run it,
change something, run it again. Every package sits under `io.github.logeshlodi.apachepoi`, so the
class names above are relative to it. [docs/learning-roadmap.md](docs/learning-roadmap.md) adds exercises.

## Running

| Goal | Command |
|---|---|
| Everything (offline lessons + local form test) | `./mvnw verify` |
| One lesson | `./mvnw test -Dtest=CellTypesTest` |
| One test method | `./mvnw test -Dtest=CellTypesTest#datesAreNumbersWithADateFormat` |
| Only the lessons, no browser | `./mvnw verify -Dexcluded.groups=live,browser` |
| Watch the browser | `./mvnw verify -Dheadless=false` |
| Another browser | `./mvnw verify -Dbrowser=firefox` (or `edge`) |
| The real demoqa.com form | `./mvnw verify -Plive` |
| Other test data | `./mvnw verify -Dtestdata.file=path/to/MyData.xlsx` |
| In order from an IDE | right-click `suites/lessons.xml` > Run |

## Project structure

```text
pom.xml                         Maven build: versions, plugins, the live profile
mvnw, mvnw.cmd, .mvn/           Maven wrapper (Maven 3.10.3)
suites/lessons.xml              All lessons in order, for IDE runs
src/main/java/io/github/logeshlodi/apachepoi/
  excel/ExcelUtils.java         Read/write helper (original method names kept)
  config/TestDataConfig.java    Paths and URL, overridable with -D properties
src/main/resources/log4j2.xml   Logging setup
src/test/java/io/github/logeshlodi/apachepoi/
  lesson00_cricket_worked_example/          Worked example: the cricket scorecard workbook
  lesson01_reading/ ... lesson09_mapping/   The Apache POI lessons
  excel/ExcelUtilsTest.java                 Lesson 10
  registration/                             Lesson 11: RegisterStudentTest, RegisterStudentLiveTest, RegisterStudentExample (main), StudentRecord
  browser/                                  DriverFactory, PracticeFormServer
src/test/resources/
  test-data/student-data.xlsx   Students for the form test (fictional)
  test-data/lesson-data.xlsx    Scores and calculator cases for lessons 2-9 (fictional)
  practice-pages/               Local copy of the registration form
docs/                           Roadmap, interview prep, enterprise notes, setup, migration, validation report
docs/learning/                  Beginner kit: start here, chapters 0-4, worked example, glossary
.github/                        CI, live-site workflow, Dependabot, templates
```

## How the form test works

```mermaid
flowchart LR
    A[student-data.xlsx] -->|ExcelUtils + @DataProvider| B[StudentRecord rows]
    B -->|one test per row| C[RegisterStudentTest]
    C -->|DriverFactory| D[Chrome / Firefox / Edge]
    D --> E[Local practice form or demoqa.com]
    C -->|PASS / FAIL| F[target/test-results/student-data-results.xlsx]
```

- The data provider reads every non-blank row into a `StudentRecord`.
- Each row opens the form fresh, fills it in, submits it, waits for the confirmation dialog and
  checks every submitted value with soft assertions.
- The result is written to a copy of the workbook, never to the committed file.
- By default the form is a local copy served by the JDK's HTTP server, so the test is fast and
  never fails because a public site changed. `-Plive` runs the same steps on demoqa.com.

## Configuration

| Property | Default | Meaning |
|---|---|---|
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `true` (Maven) | `false` opens a visible window |
| `testdata.file` | `src/test/resources/test-data/student-data.xlsx` | Workbook for the form test |
| `results.dir` | `target/test-results` | Where results workbooks are written |
| `form.url` | demoqa.com practice form | Page for the live test |

No secrets are needed anywhere in this project.

## CI

| Workflow | When | What |
|---|---|---|
| `ci.yml` | every push and pull request | Java 25 on Linux and Windows with Chrome; Firefox and Edge on Linux; reports and results workbook kept 14 days |
| `live-site.yml` | pull requests, Mondays, on demand | The form test on demoqa.com. Red here usually means the site changed |
| `dependency-review.yml` | pull requests | Flags vulnerable new dependencies |
| `docs.yml` | pushes and pull requests that change docs or workflows | Links and anchors, Markdown rules, Mermaid diagrams, actionlint |
| `security.yml` | pushes to main, pull requests, Sundays | CodeQL (Java and workflows), gitleaks on new commits, dependency review |
| Dependabot | weekly | Grouped updates for POI, Selenium, TestNG, Log4j, plugins and actions |

## More

- [Learning roadmap and exercises](docs/learning-roadmap.md)
- [Interview preparation](docs/interview-prep.md)
- [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview)
- [Enterprise notes: when to use Excel test data and when not](docs/enterprise-notes.md)
- [Setup, IDEs and troubleshooting](docs/setup-and-troubleshooting.md)
- [Migration from the Eclipse project](docs/migration-notes.md)
- [Validation report](docs/validation-report.md)
- [Changelog](CHANGELOG.md), [Contributing](CONTRIBUTING.md), [Security](SECURITY.md)

## License

[MIT](LICENSE). Apache POI, Selenium and TestNG keep their own (Apache 2.0) licences.

## Future enhancements

- Read data from CSV and JSON with the same `StudentRecord`, to compare formats.
- Event-model reading (`XSSFReader` / SAX) for very large input files.
- An Allure or Extent report that links each Excel row to its screenshot.
- Selenium Grid in Docker for parallel rows across browsers.
