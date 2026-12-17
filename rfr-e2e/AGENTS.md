# rfr-e2e — agent guide

E2E tests for Rangiffler: JUnit 6 + Playwright + Allure, with JDBC fixtures against the `rangiffler-auth` and
`rangiffler-api` MySQL schemas. Repo-wide rules: [root AGENTS.md](../AGENTS.md).

## Commands

```bash
./gradlew :rfr-e2e:compileTestJava
./gradlew :rfr-e2e:playwrightInstall
./gradlew e2e
./gradlew e2eReport
```

- `./gradlew e2e` runs all tests via `:rfr-e2e:test`; the `test` task is configured with
  `outputs.upToDateWhen { false }` so it is never skipped as `UP-TO-DATE`.
- `./gradlew e2eReport` runs `e2e` and then builds the Allure report via `:rfr-e2e:allureReport`
  (`finalizedBy`), even when tests fail.
- Running `./gradlew e2e` / `./gradlew :rfr-e2e:test` needs the live stack (MySQL, `rfr-auth`, `rfr-api`,
  frontend) and explicit user permission. `compileTestJava` is safe without it.
- `playwrightInstall` downloads Chromium used by Playwright tests.
- CI runs `:rfr-e2e:testClasses` in the `e2e` job of `.github/workflows/build.yml`.

## Configuration

Overrides come from `rfr.*` system properties or `RFR_*` environment variables (`config/TestConfig`):

- `rfr.front.url` — default `http://localhost:3001`
- `rfr.auth.url` — default `http://localhost:9001`
- `rfr.auth.jdbc.url` — default `jdbc:mysql://localhost:3306/rangiffler-auth?serverTimezone=UTC`
- `rfr.api.jdbc.url` — default `jdbc:mysql://localhost:3306/rangiffler-api?serverTimezone=UTC`
- `rfr.db.username` / `rfr.db.password` — default `root` / `secret`

## Layout

- `config/` — `TestConfig`, `PlaywrightOptions` (browser locale `en-US`).
- `data/` — `UserFixture` (creates and deletes users in both DBs), `db/` (`Databases`, `Jdbc`, `Sql`).
- `jupiter/` — `@User` annotation and `UserExtension` parameter resolver.
- `model/` — `TestUser`; `utils/` — random data helpers.
- `ui/page/` and `ui/component/` — Page Objects and reusable components.
- `test/auth/`, `test/profile/` — test classes.
- `src/test/resources/sql/auth|api/` — SQL used by fixtures; `junit-platform.properties` — JUnit config.

## Agent-specific notes

- Follow `.agents/skills/rfr-page-object/SKILL.md` for every Page Object change: `public final` classes,
  composition instead of inheritance, `private final Locator` fields initialized in the constructor, `@Step`
  in Russian, `checkThat...` methods containing only Playwright web-first assertions, no network/DB/file code
  inside Page Objects.
- Page Objects accept only `Page` in the constructor; test data setup belongs in fixtures/helpers.
- `@User TestUser` creates a user in both databases before each test via `UserExtension`/`UserFixture`; the
  fixture is stored in the JUnit `Store` and auto-closed because it implements `AutoCloseable` (JUnit 6 behavior),
  so cleanup runs automatically after the test.
- Fixtures mutate the `rangiffler-auth` and `rangiffler-api` schemas directly; never point tests at shared
  environments.
- Tests run with locale from `PlaywrightOptions` (`@UsePlaywright(PlaywrightOptions.class)` when server
  messages matter); do not weaken assertions or hardcode OS-dependent localized text.
- Read `.agents/skills/rfr-e2e-bundle/SKILL.md` before aligning API/layout with the reference homework bundle.
