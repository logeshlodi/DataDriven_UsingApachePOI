# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does
with every change. The same three diagrams are in each of these learning repositories, so you can
compare them. Words you do not know are in the [glossary](learning/glossary.md).

## 1. The parts

The reusable helper is in `src/main`; the lessons and the form test are in `src/test`. Arrows show
who uses whom.

```mermaid
flowchart TB
  subgraph Tests[src/test: one package per lesson]
    L0[lesson00_cricket_worked_example<br/>ScorecardWorkbook, Batter, StrikeRate]
    L[lesson01_reading ... lesson09_mapping]
    EU[excel.ExcelUtilsTest<br/>lesson 10]
    REG[registration<br/>lesson 11: RegisterStudentTest]
    BR[browser<br/>DriverFactory, PracticeFormServer]
  end
  subgraph Main[src/main: shared by every test]
    X[excel.ExcelUtils<br/>read and write by header, no static state]
    CFG[config.TestDataConfig<br/>paths, -Dtestdata.file, -Dresults.dir, -Dform.url]
  end
  subgraph Resources[src/test/resources]
    TD[test-data: student-data.xlsx, lesson-data.xlsx]
    PP[practice-pages: student-registration.html]
  end
  L0 & L & EU & REG --> X
  L0 & REG --> CFG
  L & EU --> TD
  REG --> TD
  REG --> BR
  BR --> PP
  BR --> SM[Selenium Manager] --> B[Real browser]
  L0 & L & REG --> OUT[(target/: results copies,<br/>lesson output, reports)]
  POI[Apache POI] --- X
```

Three decisions hold it together:

- **Committed data is read, never written.** Every test that writes copies the workbook under
  `target/` first, so a run never leaves a changed file in Git.
- **One helper with no static state.** `ExcelUtils` keeps its own workbook per object and is
  `AutoCloseable`, so parallel rows cannot read each other's sheet and files are always closed.
- **Local pages and built-in data.** The form test uses a local copy of the form, and the worked
  example builds its own workbook, so every laptop and CI run gets the same result. Only `-Plive`
  uses a public site.

## 2. What happens when one test runs

The worked example's batter check, from start to finish.

```mermaid
sequenceDiagram
  autonumber
  participant N as TestNG
  participant T as CricketScorecardTest
  participant W as ScorecardWorkbook
  participant E as ExcelUtils
  participant F as Files under target/
  N->>T: @BeforeClass buildTheScorecard()
  T->>W: create(FILE)
  W->>F: write cricket-scorecard.xlsx (formulas worked out)
  T->>F: copy to test-results/cricket-scorecard-results.xlsx
  N->>T: @DataProvider batters()
  T->>E: setExcelFile(FILE, "Batting"), getRowData(row)
  E-->>T: one Batter per row
  loop once per batter
    N->>T: strikeRateFormulaMatchesTheScorecard(batter)
    T->>T: assertEquals(strikeRate, expectedStrikeRate)
    N->>T: @AfterMethod recordResult(result)
    T->>E: setCellValue(row, "result", "PASS" or "FAIL")
    E->>F: save the results copy
  end
  N->>N: write target/surefire-reports
```

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> CI
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams, actionlint]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  PR --> DR[Dependency review]
  PR --> LIVE[Live site: form test on demoqa.com<br/>also Mondays]
  subgraph CI[Build and test: ci.yml]
    V[test: Java 25 on Ubuntu and Windows<br/>every test, Chrome headless] --> SUM[Test summary on the run page]
    OB[other-browsers: form test<br/>in Firefox and Edge] --> SUM
  end
  CI --> ART[Reports and results workbooks<br/>as downloadable artifacts]
  DB[Dependabot, weekly] --> PR
  SUN[Weekly, Sunday] --> CLEAN[Branch clean-up:<br/>delete merged branches]
```

- **The everyday checks** are the build and test jobs, the docs check and security.
- **The live site job** uses a public site that can change or go down for reasons that have nothing
  to do with this code, so a red run there usually means the site changed.
- Every test job shows a short test summary (passed, failed, skipped) on its run's page, and keeps the
  reports and results workbooks as artifacts for 14 days.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Enterprise notes](enterprise-notes.md): how a company would run this at scale
