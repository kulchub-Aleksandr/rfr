# rfr-api — agent guide

GraphQL backend and OAuth 2.0 Resource Server. Detailed docs: [README.md](README.md). Repo-wide rules:
[root AGENTS.md](../AGENTS.md).

## Commands

See `README.md` for MySQL, `bootRun` and smoke checks. Agent-specific:

```bash
cd rfr-api
../gradlew :rfr-api:build        # compiles + runs DGS codegen, does NOT validate HQL
../gradlew :rfr-api:generateJava # regenerate io.student.rangiffler.model.* only
```

Both backends from the repo root: `./gradlew runAll`.

## Agent-specific notes

- `UserConnection` / `PhotoConnection` map to `org.springframework.data.domain.Page<...>`
  (`build.gradle` `generateJava.typeMapping`); return `Page<T>` / `Slice<T>` from
  `@QueryMapping`/`@SchemaMapping`, never declare connection types. Models live under
  `io.student.rangiffler.model.types.*` and must not be hand-written.
- GraphQL pagination args must be `@Nullable Integer` (schema `Int`); clients may send explicit `null`.
  Defaults: `UserQueryController` 0/10, `FeedMockQueryController` 0/12.
- Build with `./gradlew` (not IDE output): the root build adds `-parameters`, and Spring GraphQL
  `@Argument` names depend on it.
- HQL in `@Query` is validated only at application startup against live MySQL; a green `./gradlew build`
  does not prove the queries work.
- Jackson 3 (`tools.jackson.databind.*`) is used in the mock layer; do not import
  `com.fasterxml.jackson.databind.*`.
- Friendship mutations take **API** UUIDs, not auth UUIDs. GraphQL errors always return HTTP 200; the
  classifications are listed in `README.md#ошибки` and the frontend renders only `BAD_REQUEST` / `NOT_FOUND`.
- Flyway only (`ddl-auto: none`, `open-in-view: false`); add changes as `V2__...sql`.
- There are no unit/integration tests in this module; verify changes by running the server or via e2e tests in `rfr-e2e` (see its AGENTS.md).
