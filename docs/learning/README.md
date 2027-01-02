# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full lesson list with every exercise is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>cricket scorecard workbook]
  WE --> S1[1. Reading<br/>lessons 1-3]
  S1 --> S2[2. Writing<br/>lessons 4-7]
  S2 --> S3[3. Data-driven tests<br/>lessons 8-10]
  S3 --> S4[4. Selenium form<br/>lesson 11]
  S4 --> I[Interview prep]
```

One lesson at a time is always `./mvnw test -Dtest=CellTypesTest` (change the class name). The
commands below run a whole step at once: a comma between class names runs them all.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test -Dtest=ReadCellsTest` | Change the expected first name in `ReadCellsTest` and read the failure | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: cricket scorecard workbook](worked-example-cricket.md) | `./mvnw test -Dtest='io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example.**'` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [Reading](01-reading.md): cells, loops, cell types | `./mvnw test -Dtest='ReadCellsTest,IterateRowsTest,CellTypesTest'` | Read another student's email by header name | [Quiz](01-reading.md#quiz), [interview sections 1 and 2](../interview-prep.md) |
| 2 | [Writing](02-writing.md): new workbooks, updates, `.xls` and `.xlsx`, streaming | `./mvnw test -Dtest='CreateWorkbookTest,UpdateWorkbookTest,XlsVersusXlsxTest,StreamingWriteTest'` | Remove `evaluateAll()` in lesson 5 and read the failure | [Quiz](02-writing.md#quiz) |
| 3 | [Data-driven tests](03-data-driven-tests.md): data providers, rows to records, the helper | `./mvnw test -Dtest='ExcelDataProviderTest,RowToRecordTest,ExcelUtilsTest'` | Switch a calculator row off with `run = N` | [Quiz](03-data-driven-tests.md#quiz) |
| 4 | [Selenium form](04-selenium-form.md): one form per Excel row, results written back | `./mvnw test -Dtest=RegisterStudentTest -Dheadless=false` | Add a fourth student to `student-data.xlsx` | [Quiz](04-selenium-form.md#quiz) |
| Next | [Enterprise notes](../enterprise-notes.md), [learning roadmap exercises](../learning-roadmap.md) | `./mvnw verify` | Do one roadmap exercise a day | [Interview prep](../interview-prep.md) |

At about an hour a day, steps 0 to 2 take a week, and steps 3 and 4 another week.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command. Then open the workbook it wrote under `target/` in Excel or LibreOffice.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
