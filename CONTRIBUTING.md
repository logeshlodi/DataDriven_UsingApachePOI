# Contributing

This is a personal learning repository, but issues and pull requests are welcome.

## Workflow

1. Create a branch: `git switch -c feature/short-description`.
2. Make the change and run `./mvnw verify`.
3. Open a pull request into `main`. The template lists the checks; CI must pass on Linux,
   Windows, Firefox and Edge.

## Adding a lesson or example

- Put it in the lesson package it belongs to (or a new `lessonNN_topic` package), in a class
  ending with `Test`.
- Start the class with a Javadoc that says what it teaches and why.
- Assert on the result. Print only as a learning aid.
- Read committed workbooks; write only under `target/`.
- Browser tests go in `groups = "browser"`; tests that use a public website in `groups = "live"`.
- Add the class to `suites/lessons.xml`, the README lesson table and, if useful, a question to
  `docs/interview-prep.md`.

## Changing test data

- Keep a header row, one record per row, and no merged cells in data areas.
- Use fictional people and the `example.com` domain. Never real names, addresses, passwords or
  tokens.
- `ExcelUtilsTest` checks the structure of `student-data.xlsx`; update it if you add a column.

## Style

- Java naming conventions, 4-space indentation (`.editorconfig`), UTF-8.
- One concept per test.
