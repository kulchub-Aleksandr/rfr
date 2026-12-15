# rfr-auth — agent guide

OAuth 2.1 / OIDC authorization server and user-account store. Detailed docs: [README.md](README.md).
Repo-wide rules: [root AGENTS.md](../AGENTS.md).

## Commands

See `README.md` for MySQL, `bootRun`, discovery check and OAuth flow details. Agent-specific:

```bash
cd rfr-auth
../gradlew :rfr-auth:build
```

Both backends from the repo root: `./gradlew runAll`.

`rfr-auth` has no dependency on `rfr-api`; start it first because `rfr-api` needs its JWKS.

## Agent-specific notes

- Roles/authorities live in the database (`read`/`write`). Static analysis / IDE "security roles" views
  show only `ANONYMOUS`.
- Chain order matters: OAuth/OIDC endpoints must be served by `@Order(1)` in
  `config/RangifflerAuthServiceConfig`, otherwise the form-login chain intercepts them.
- If you add a public page, extend the `permitAll` matcher list in `defaultSecurityFilterChain`.
- `GlobalExceptionHandler` (`@ControllerAdvice`) renders the `error` view; `CustomErrorController` reads
  servlet error attributes into the same template. Keep them consistent.
- `application.yaml` is authoritative for token lifetimes and OAuth client settings.
- Signing key rotation on restart invalidates all previously issued tokens.
- No tests exist in this module (`rfr-e2e` has only a placeholder `SimpleTest`). Verify changes by running
  the server, registering a user, and completing the authorization-code flow.
