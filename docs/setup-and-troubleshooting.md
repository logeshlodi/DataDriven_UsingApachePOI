# Setup and troubleshooting

## Install

1. A JDK 25, for example Eclipse Temurin from adoptium.net. Check with `java -version`.
2. Git.
3. For lesson 11, a browser: Chrome, Firefox or Edge. Selenium Manager downloads the driver.

Maven is not needed: `./mvnw` (Windows: `mvnw.cmd`) downloads Maven 3.10.3 on first use.

## IDEs

| IDE | Open | Run a lesson |
|---|---|---|
| IntelliJ IDEA | File > Open > the repository folder | Green arrow next to the class, or right-click `suites/lessons.xml` > Run |
| Eclipse | File > Import > Maven > Existing Maven Projects (install the TestNG plugin from the Marketplace) | Right-click the class > Run As > TestNG Test |
| VS Code | Open the folder; accept the recommended Java extensions | Testing view, or the Run link above each test |

Set the project JDK to 25. IDE runs are headless too, because `DriverFactory` defaults to
`headless=true`; add `-Dheadless=false` to the run configuration's VM options to see the browser.

## Common problems

| Symptom | Cause and fix |
|---|---|
| `Rule 0: RequireJavaVersion failed` | The build uses an older JDK. Point `JAVA_HOME` at a JDK 25. |
| `NoSuchFileException: src/test/resources/test-data/student-data.xlsx` | Tests run from another folder. Run from the repository root, or set the IDE working directory to it. |
| `IllegalStateException: Cannot get a STRING value from a NUMERIC cell` | Use `DataFormatter` or `ExcelUtils.getCellData` (lesson 1). |
| A number shows as `9.876500001E9` | Same cause: the raw double was printed. Use `DataFormatter`. |
| `Sheet 'X' not found` | The tab name in Excel differs (spaces, case). `ExcelUtils` names the file in the message. |
| The file is locked / `The process cannot access the file` (Windows) | The workbook is open in Excel, or a stream was not closed. Close Excel; use try-with-resources. |
| `NoSuchDriverException` / `Unable to obtain: chromedriver` | Selenium Manager could not download the driver (no internet or a proxy). Set `HTTPS_PROXY`, or install the browser and run once with internet to cache the driver. |
| `SessionNotCreatedException: Chrome instance exited` on Linux | Missing browser libraries or sandbox. Run headless; in CI see the Edge sandbox step in `ci.yml`. |
| Live test fails, local test passes | demoqa.com changed or showed an advert. Read the failing assertion in the report, and check whether the `live-site` workflow on `master` fails too. |
| `ElementClickInterceptedException` | Something covers the element. The test scrolls it into view and falls back to a JavaScript click. |
| Results workbook missing | It is written to `target/test-results/`, which `./mvnw clean` deletes. |

## CI

Workflows are in `.github/workflows`. To run them by hand: Actions tab > pick a workflow >
Run workflow. Test reports and results workbooks are under each run's Artifacts.
