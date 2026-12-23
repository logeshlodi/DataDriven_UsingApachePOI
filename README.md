# DataDriven_UsingApachePOI

Data-driven testing in Java: read test data from Excel with Apache POI, run a Selenium test once
per row with TestNG, and write PASS or FAIL back to a workbook.

> A fuller guide (learning roadmap, interview preparation, validation report) is on its way.

## Run it

Needs Java 25 (Temurin recommended). Maven is downloaded by the wrapper.

```bash
./mvnw verify                      # Excel tests + the form test on a local practice page (Chrome, headless)
./mvnw verify -Dheadless=false     # watch the browser
./mvnw verify -Dbrowser=firefox    # or edge
./mvnw verify -Plive               # the same form test on demoqa.com
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

Results are saved to `target/test-results/TestData-results.xlsx`.

Moving from the old Eclipse project? See [docs/MIGRATION.md](docs/MIGRATION.md).
