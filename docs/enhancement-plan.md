# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of
these learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Lessons | Eleven lessons from reading one cell to a data-driven Selenium form, plus a cricket worked example (lesson 0), all run in CI |
| Test data | Two committed workbooks with made-up people; the worked example builds its own scorecard workbook |
| Browsers | Chrome on Ubuntu and Windows, Firefox and Edge on Ubuntu, and the real demoqa.com form in its own workflow |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), five chapters, a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | Build and tests, other browsers, live site, docs check, security scan, dependency review, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example on a cricket scorecard workbook built by code: Batting, Bowling and Summary sheets, formula checks, two data providers and a result column (`lesson00_cricket_worked_example`)
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links and diagrams
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on every CI run's page

## Next, in order

1. **Colour the result column.** Write PASS in green and FAIL in red with shared styles (lesson 4),
   and add a summary row with the pass count, so the results workbook reads like a report.
2. **Read CSV and JSON too.** The same `Batter` record filled from a CSV file (OpenCSV) and a JSON
   file (Jackson), to show that the data source can change while the test stays the same.
3. **A points table example.** A second cricket workbook with a league table and net run rate
   formulas, checked row by row, for practice with `SUMIF` and sorting.
4. **Check the committed workbooks in CI.** A small test that fails when a committed `.xlsx` has merged
   cells in a data area, an empty header or a formula error, before any lesson reads it.
5. **Move the form steps into a page object.** `RegisterStudentTest` still finds the fields itself;
   a `RegistrationPage` class would show the pattern the Selenium repository teaches.
6. **Parallel data provider rows in CI.** Run lesson 8's `Iterator` provider with `parallel = true`
   in one job, to prove that `ExcelUtils` has no shared state.

## Not planned

- A database or a test management tool as the data source: other repositories teach those, and Excel
  is the point of this one.
- Writing results back into the committed test data: results always go to a copy under `target/`.
