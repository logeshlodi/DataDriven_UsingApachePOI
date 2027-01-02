# Start here

This repository has eleven lessons and one cricket worked example, all about test data in Excel.
Nobody needs all of it on day one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then steps 1 and 2 | Streaming (lesson 7), the Selenium form test, the live site |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Steps 1 to 3 | `.xls` files (lesson 6) and streaming until step 3 works |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on test data | The worked example's "test it by hand first", then steps 1 to 4 | Streaming until the form test works |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Steps 3 and 4, then [interview prep](../interview-prep.md) | Step 0 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 25 and Git. See [Setup](../setup-and-troubleshooting.md).
- Nothing else for steps 0 to 3: `./mvnw` downloads Maven and the libraries. No browser, no Excel.
- For step 4 only, a browser (Chrome, Firefox or Edge). Selenium Manager finds the browser driver.
- No internet needed for the tests themselves: the workbooks are in `src/test/resources/test-data`
  or built by the tests, and the form is a local copy in `src/test/resources/practice-pages`.
- Excel or LibreOffice is nice to have, to open the workbooks the tests write under `target/`.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-apache-poi-excel.git
cd learn-apache-poi-excel
./mvnw test -Dtest=CricketScorecardTest   # the worked example, no browser, about a minute the first time
./mvnw test -Dtest=ReadCellsTest          # lesson 1: open a workbook and read one cell
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Then open `target/test-results/cricket-scorecard-results.xlsx` in Excel or LibreOffice: the result
column says PASS for every batter. Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
