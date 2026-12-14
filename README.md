# HxDR GeoCloud tests

UI (Playwright) and API (GraphQL) tests for a public shared asset in HxDR GeoCloud,
written in Java with TestNG and Allure reports.

## Requirements

- Java 25 or newer
- Nothing else: the Maven Wrapper (`./mvnw`) downloads Maven 3.9, and Playwright downloads its browsers on the first run

## Run the tests

```bash
./mvnw clean test                           # UI tests (default)
./mvnw clean test -Denv=api -Dsuite=api     # API tests
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

### Options

| Option | Default | Description |
|---|---|---|
| `-Denv=ui\|api` | `ui` | Test type; selects the base URL from `config.properties` |
| `-Dsuite=ui\|api` | `ui` | TestNG suite in `src/test/resources/suites/` |
| `-Dbrowser=chromium\|firefox\|webkit` | `chromium` | Browser for UI tests |
| `-Dbase.url=...` | from config | Run against another host |
| `-Dheadless=false` | `true` | Show the browser window |
| `-Dslow.mo.ms=500` | `0` | Pause before every browser action, to watch a run |
| `-Dtest=SharingCodesTest` | | Run one test class instead of the suite (with its `-Denv`) |

Defaults for `env`, `suite` and `browser` are in `pom.xml`; the other settings are in
`src/main/resources/config.properties`.

## Allure report

```bash
./mvnw allure:serve     # build the report and open it in the browser
./mvnw allure:report    # build a static report in target/site/allure-maven-plugin
```

When a UI test fails, a screenshot and a Playwright trace are attached to it in the report
and saved to `target/playwright/`. Open a trace at https://trace.playwright.dev.

## GitHub Actions

**Actions → Tests → Run workflow**: choose env, suite and browser. The Allure report is published
to GitHub Pages, and the run summary shows its link.
One-time setup: **Settings → Pages → Source: GitHub Actions**.

## Project structure

```
src/main/java/com/hexagon/
  api/client/       GraphQL client, API steps, Allure request/response attachments
  api/model/        API response types
  ui/pages/         Page objects (shared asset page, sidebar, measurements block)
  ui/driver/        Browser launch
  common/           Config, JSON reader
src/main/resources/
  config.properties        Base URLs and browser settings
  graphql-documents/       GraphQL queries
src/test/java/com/hexagon/
  ui/tests/, api/tests/    Tests and their base classes
  data/                    Test data (shared asset, expected UI values)
src/test/resources/
  suites/                  TestNG suites (ui.xml, api.xml)
  expected/                Expected API values (JSON)
```
