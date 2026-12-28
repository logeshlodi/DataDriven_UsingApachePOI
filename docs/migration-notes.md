# Migration notes (version 1 to version 2)

Version 1 was an Eclipse project in the `DataDriven_UsingApachePOI/` folder, with 110 jars (50 for POI, 60 for Selenium) added
by hand from `D:\Automation Dependency\...`. Version 2 is a Maven project at the repository root,
so it builds the same way on any machine, in any IDE and in CI.

## Where each file went

| Version 1 | Version 2 | Why |
|---|---|---|
| `DataDriven_UsingApachePOI/src/utilities/ExcelUtils.java` | `src/main/java/io/github/logeshlodi/apachepoi/excel/ExcelUtils.java` | Maven's place for reusable code. Same class and method names. |
| `DataDriven_UsingApachePOI/src/utilities/Constants.java` | `src/main/java/io/github/logeshlodi/apachepoi/config/TestDataConfig.java` | Renamed from `Constants`; the Windows-only path became a cross-platform `Path`. |
| `DataDriven_UsingApachePOI/src/testCases/RegisterStudentTest.java` | `src/test/java/io/github/logeshlodi/apachepoi/registration/RegisterStudentTest.java` | Maven's place for tests. Java package names are lower case by convention, so `testCases` became `testcases`, and later `registration` under the base package. |
| `DataDriven_UsingApachePOI/src/testData/TestData.xlsx` | `src/test/resources/test-data/student-data.xlsx` | Maven's place for test files, with a lowercase kebab-case name. |
| `.classpath`, `.project`, `.settings/` (both copies) | removed | Eclipse, IntelliJ and VS Code now read `pom.xml`. The old `.classpath` pointed at jars on one PC's `D:` drive. |
| root `.gitignore` | rewritten | The old one ignored the whole `DataDriven_UsingApachePOI/` project folder. |

## Behaviour changes

- `RegisterStudentTest` is a TestNG test with a `@DataProvider` instead of a `main` method, so
  each Excel row is a separate test in the report.
- Results (PASS/FAIL) are written to `target/test-results/student-data-results.xlsx`, a copy. The
  committed `student-data.xlsx` is never changed by a test run.
- The test data has a `gender` column (F) and a `result` header (G). Version 1 always picked
  Male and wrote the result into an untitled column G.
- The test data now holds three fictional people on the reserved `example.com` mail domain,
  instead of one row with the author's own first name.
- The form test runs against a local copy of the form by default. The demoqa.com version is
  `RegisterStudentLiveTest`, run with `./mvnw verify -Plive`.
- `./Extension/AdblockPlus.crx` is no longer loaded. The file was never in the repository, so
  version 1 failed before the browser opened on any other machine.
- `System.setProperty("webdriver.chrome.driver", ...)` is gone: Selenium Manager finds the driver.

## Opening the project in an IDE

- IntelliJ IDEA: File > Open, pick the repository folder (it finds `pom.xml`).
- Eclipse: File > Import > Maven > Existing Maven Projects.
- VS Code: open the folder with the Extension Pack for Java installed.

## Restored from the old version

A check of version 1 (and the `laptop-files` branch) against version 2 found one way of running
the example that version 2 had dropped. It is back:

| Version 1 | Now |
|---|---|
| `RegisterStudentTest` as a plain `main` program: read the cells by column number in a loop, JavaScript click on the gender radio button, scroll to the bottom, write PASS/FAIL into column G | `src/test/java/io/github/logeshlodi/apachepoi/registration/RegisterStudentExample.java` (run it as a Java application), checked in CI by `RegisterStudentExampleTest`; the TestNG version `RegisterStudentTest` is unchanged |

Not restored: the version 1 `TestData.xlsx` row (it held the author's own name; the fictional
rows in `student-data.xlsx` replace it) and the `AdblockPlus.crx` extension (never committed).
