# Chapter 4: the Selenium form (lesson 11)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 3: data-driven tests](03-data-driven-tests.md), and a browser (Chrome, Firefox or Edge)
- **By the end you can:** explain a data-driven browser test from the Excel row to the PASS or FAIL in the results workbook

## The big picture

```mermaid
flowchart LR
  X[student-data.xlsx] -->|"@DataProvider students"| SR[StudentRecord per row]
  SR -->|one run per row| T[RegisterStudentTest]
  T -->|DriverFactory| B[Chrome, Firefox or Edge]
  B --> P[Local practice form<br/>PracticeFormServer]
  B -.->|"-Plive only"| L[demoqa.com form]
  T -->|wait for the dialog,<br/>soft assertions| V{PASS or FAIL?}
  V -->|"@AfterMethod"| R[target/test-results/<br/>student-data-results.xlsx]
```

## Idea: one form submission per Excel row

### What it is

[`RegisterStudentTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/registration/RegisterStudentTest.java)
reads each student row into a `StudentRecord`, opens the registration form, types the student's
details, presses Submit and checks the "Thanks for submitting the form" dialog.

### Why we need it

This is the pattern most companies mean by "Excel-driven automation": testers add rows, and the same
browser steps run for every row. Lessons 1 to 10 are the parts; this lesson puts them together.

### Cricket comparison

A selection trial. Every player on the list goes through the same drills, one after another, and
each gets their own mark. A new player on the list means one more trial, not a new set of drills.

### In this repository

The data provider `students` reads the sheet with `ExcelUtils`. `registerStudent` opens the page fresh
for every row, so one row cannot leave the form half filled for the next. Run it and watch:
`./mvnw test -Dtest=RegisterStudentTest -Dheadless=false`.

[`RegisterStudentExample.java`](../../src/test/java/io/github/logeshlodi/apachepoi/registration/RegisterStudentExample.java)
is the same flow as the original 2021 plain `main` program.

### Common mistake

Finding the fields once, before the loop. After the first submit the page changes, and the old
elements are "stale". The 2021 version did that; open the page and find the fields for each row.

## Idea: a local practice page

### What it is

[`PracticeFormServer.java`](../../src/test/java/io/github/logeshlodi/apachepoi/browser/PracticeFormServer.java)
serves a local copy of the form,
[`student-registration.html`](../../src/test/resources/practice-pages/student-registration.html),
with the JDK's own HTTP server on your machine.

### Why we need it

A public site can be slow, change its layout or show adverts. Then the test fails although your code
is fine. A local page gives the same result on every laptop and every CI run.

### Cricket comparison

Practising in your own nets instead of at a public park. The pitch is the same every day, and no one
walks across it in the middle of your over. You still play real matches, just not every day.

### In this repository

`./mvnw verify` uses the local page. The real site is only used with `-Plive`, in
[`RegisterStudentLiveTest.java`](../../src/test/java/io/github/logeshlodi/apachepoi/registration/RegisterStudentLiveTest.java)
and the `live-site.yml` workflow (on pull requests and on Mondays), whose red run usually means
the site changed.

### Common mistake

Pointing the everyday build at a public site. One morning it is down, the build is red, and people
learn to ignore red builds. Keep public sites in a separate, non-blocking job.

## Idea: wait for the dialog, then check every value

### What it is

An **explicit wait** (`WebDriverWait` with `ExpectedConditions.visibilityOfElementLocated`) pauses
until the dialog is visible. A **soft assertion** (`SoftAssert`) checks every submitted value and
reports all the differences together at `assertAll()`.

### Why we need it

The dialog appears a moment after the click. Reading too early fails even when nothing is broken.
Soft assertions show every wrong field in one run, instead of only the first.

### Cricket comparison

A fielder under a high catch watches the ball and closes their hands when it arrives, not after a
fixed two seconds. Soft assertions are the umpire noting every fault in an over (a no-ball, a wide)
and reporting them all at the end of it.

### In this repository

`registerStudent` waits for `By.id("example-modal-sizes-title-lg")` for up to 15 seconds, then checks
name, email, gender, mobile and address with `softly.assertEquals(...)` and ends with
`softly.assertAll()`.

### Common mistake

Using `Thread.sleep(3000)`. It always waits 3 seconds, even when the page is ready, and still fails
on a slow day. Wait for the thing the test needs.

## Idea: PASS or FAIL back to Excel, in a copy

### What it is

After each row, the `@AfterMethod` method `recordResult` writes `PASS` or `FAIL` into that student's
`result` column, in a copy of the workbook under `target/test-results/`.

### Why we need it

People who gave you the data can open one file and see which rows failed. The copy keeps the
committed test data unchanged, so a test run never leaves a changed file in Git.

### Cricket comparison

The scorer's copy of the team sheet, with a tick or a cross next to each player after the trial.
The official squad list stays clean.

### In this repository

`setUp` copies `student-data.xlsx` to `TestDataConfig.resultsFile(...)`, and `recordResult` calls
`ExcelUtils.setCellValue(row, "result", outcome, resultsFile)`. The worked example does the same for
every batter: [step 7](worked-example-cricket.md#step-7-pass-or-fail-into-the-result-column-of-a-copy).

### Common mistake

Saving results into `src/test/resources`. Every run then changes a file in Git, and two people
running tests at the same time overwrite each other's results.

## Try it yourself

1. Run the form test in another browser: `./mvnw test -Dtest=RegisterStudentTest -Dbrowser=firefox`.
2. Add a fourth, made-up student (an `example.com` email) to `student-data.xlsx` and watch the extra
   run. Remember that `ExcelUtilsTest` checks the file's columns.
3. Open `target/test-results/student-data-results.xlsx` and find the result column.

## Quiz

1. Why is the page opened fresh for every row?
   <details><summary>Answer</summary>So one row cannot leave the form changed or a dialog open for the next, and no element goes stale.</details>
2. Why does the default build use a local copy of the form?
   <details><summary>Answer</summary>A public site can change or go down; a local page gives the same result on every machine and CI run.</details>
3. What is the difference between `Assert` and `SoftAssert`?
   <details><summary>Answer</summary><code>Assert</code> stops at the first failure; <code>SoftAssert</code> records every failure and reports them all at <code>assertAll()</code>.</details>
4. Where do the results go, and why not into the test data file?
   <details><summary>Answer</summary>Into a copy under <code>target/test-results/</code>, so the committed file never changes during a run.</details>

## Summary

- One browser run per Excel row, each with its own report line.
- A local page by default; the public site only with `-Plive`.
- Wait for the dialog; check every field with soft assertions.
- Write PASS or FAIL into a copy, never into the test data.

## Next

[Enterprise notes](../enterprise-notes.md) and the exercises in the [learning roadmap](../learning-roadmap.md).
Interview questions for lesson 11 are in section 6 of [interview-prep.md](../interview-prep.md).
