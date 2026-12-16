# AGENTS.md

Rangiffler (rfr) — QA.GURU Advanced diploma project: a GraphQL travel app (map, photo feed, friends). Per-module READMEs and AGENTS.md are the source of truth for module details.

## Modules (проверка wf)
| Module | Role | Port |
|---|---|---|
| [rfr-api](rfr-api/README.md) ([AGENTS.md](rfr-api/AGENTS.md)) | GraphQL backend, OAuth 2.0 Resource Server | 8081 |
| [rfr-auth](rfr-auth/README.md) ([AGENTS.md](rfr-auth/AGENTS.md)) | OAuth 2.1 / OIDC authorization server, user accounts | 9001 |
| [rfr-gql-client](rfr-gql-client/README.md) ([AGENTS.md](rfr-gql-client/AGENTS.md)) | React + TypeScript SPA frontend | 3001 |
| [rfr-e2e](rfr-e2e/AGENTS.md) | E2E tests (JUnit 6 + Playwright + Allure) | — |

## Repo layout
- Gradle multi-project (root `settings.gradle` includes **only** `rfr-api`, `rfr-auth`, `rfr-e2e`).
- `rfr-gql-client/` is a **separate npm/Vite project** (React 19 + TS + Apollo), NOT part of the Gradle build.
- Java 25 (Gradle toolchain), Gradle 9.7.1 (use `./gradlew`), Spring Boot 4.1; MySQL 8.4 on 3306 (root/secret).

## Code style
- No comments and no Javadoc in code (Java, TypeScript, SQL, configs). Prefer clear names, small methods, and explicit types; delete stale comments when editing a file. Annotations (`@Step`, `@Test`, ...) are not comments.

## Commands
- DB: `docker compose up -d --wait mysql` (from root) — starts MySQL via `compose.yaml` and waits for the healthcheck.
- Startup order: MySQL → `rfr-auth` → `rfr-api` → frontend. Exact commands are in each module's README/AGENTS.
- Both backends (from root): `./gradlew runAll` — runs `:rfr-auth:bootRun` and `:rfr-api:bootRun` in parallel (requires `org.gradle.parallel=true` in `gradle.properties`).
- E2E (from root): `./gradlew e2e` — runs all `rfr-e2e` tests (`:rfr-e2e:test`, Playwright UI tests); no backend unit tests. See "Running tests" for when it may be run.
- Frontend (from root): `cd rfr-gql-client && npm ci && npm run dev` (port 3001). `npm ci` installs strictly from `package-lock.json` for clean/reproducible setups; use `npm install <pkg>` when adding or updating dependencies.

## Running tests
- Do **not** run `./gradlew e2e` / `./gradlew :rfr-e2e:test` or start the e2e stack (MySQL, `rfr-auth`, `rfr-api`, frontend) without explicit user permission.
- Explicit permission = the task asks to run/fix the tests or the user confirms. "Write/add a test" is not permission to run the suite.
- Safe without asking: `./gradlew :rfr-e2e:compileTestJava`, `./gradlew build` (Gradle modules), and `npm run build` / `npm run lint` in `rfr-gql-client`.
- Reasons: e2e needs the live stack and mutates the `rangiffler-*` schemas through fixtures.

## Git / PR
- `origin` is the personal fork `kulchub-Aleksandr/rfr`; `upstream` is `qa-guru/rfr`. Push branches to `origin`; homework PRs target the fork, not upstream.
- `AGENTS.md` (root and per-module) and `.agents/skills/**` are tracked. Only `docs/` and `.kilo/` stay local.
- Full PR workflow: see `.agents/skills/rfr-pr-workflow/SKILL.md`.
