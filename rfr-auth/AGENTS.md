# rfr-auth — agent guide

OAuth 2.1 / OIDC authorization server and the user-account store for Rangiffler. Mints the access tokens
that `rfr-api` validates via JWKS. `README.md` in this directory is the detailed source of truth; this file
is the short map for agents. Repo-wide rules live in the root `AGENTS.md`.

Stack: Java 25, Spring Boot 4.1.1, Spring Security 7 + Spring Authorization Server, Spring Data JPA,
Flyway, Thymeleaf, MySQL 8.4. Port `9001`, issuer `http://localhost:9001`, schema `rangiffler-auth`.

## Commands

```bash
# MySQL first (destructive: removes ALL docker containers) — from repo root
bash localenv.sh

cd rfr-auth
../gradlew bootRun
../gradlew :rfr-auth:build

curl http://localhost:9001/.well-known/openid-configuration
```

This service has no dependency on `rfr-api`; start it first because `rfr-api` needs its JWKS.

## Security configuration

`config/RangifflerAuthServiceConfig` defines two chains:

1. **`@Order(1)` authorization server** — matches `authorizationServer.getEndpointsMatcher()`: all
   `/oauth2/**`, `/.well-known/**`, `/userinfo`, `/connect/logout`. Unauthenticated HTML requests are
   redirected to `/login` (`LoginUrlAuthenticationEntryPoint` + `MediaTypeRequestMatcher`), session
   invalidation goes to `/login`. CORS is applied here. Custom public-client authentication is wired only
   for the revocation endpoint (see below).
2. **`@Order(2)` application** — `permitAll` for `/.well-known/**`, `/register`, `/error`, `/images/**`,
   `/styles/**`, `/scripts/**`, `/fonts/**`; form login at `/login`; everything else authenticated.

Beans: `JWKSource` (RSA 2048 generated **at every startup**, `kid` is a random UUID), `JwtDecoder`,
`AuthorizationServerSettings` (issuer = `rangiffler-auth.base-uri`), `PasswordEncoder`
(`PasswordEncoderFactories.createDelegatingPasswordEncoder`, so stored passwords are `{bcrypt}...`).

### Tokens

- `AccessTokenCustomizer` edits **access tokens only**: adds `aud` = `rangiffler-api.audience`
  (`rangiffler-api`) and `authorities` from the user's `authority` rows, dropping Spring Security 7's
  internal `FACTOR_*` authorities. `sub` is the username.
- `application.yaml` token settings: access token `30m`, authorization code `5m`. OIDC id_token lifetime is
  fixed at 30m by the framework. `README.md`'s token table still says 10m for the access token — the YAML is
  authoritative.
- No refresh token for the public client. After access-token expiry the SPA gets 401 from `rfr-api` and
  re-runs authorization; an existing `rfr-auth` session (30m) avoids re-entering the password.
- Signing key rotation on restart invalidates all previously issued tokens.

### OAuth client (`application.yaml`)

`spring.security.oauth2.authorizationserver.client.oidc-client`: `client-id: client`, auth method `none`
(public SPA, no secret), grant `authorization_code`, PKCE required (`require-proof-key: true`), redirect
`http://localhost:3001/authorized`, post-logout `http://localhost:3001/logout`, scopes `openid`/`profile`,
consent required but not shown for `openid` alone.

### Public-client revocation

Spring Authorization Server only lets `none` clients authenticate on the token endpoint with a PKCE
`code_verifier`, so `/oauth2/revoke` from the SPA would fail with `401 invalid_client`.
`PublicClientRevocationAuthenticationConverter` + `PublicClientRevocationAuthenticationProvider` recognize
the public client by `client_id` **only on the revocation endpoint** (as RFC 7009 allows). Revocation is
recorded in the in-memory authorization store; `rfr-api` validates JWTs locally and does not see revocations,
so a revoked access token is still accepted until `exp`.

Endpoints: `/oauth2/authorize`, `/oauth2/token`, `/oauth2/revoke`, `/oauth2/introspect` (confidential clients
only), `/oauth2/jwks`, `/.well-known/openid-configuration`, `/userinfo`, `/connect/logout`, `/login`,
`/register`.

## Web layer (Thymeleaf MVC)

| Class | Routes |
|---|---|
| `LoginController` | `GET /login`, `GET /` |
| `RegisterController` | `GET /register`, `POST /register` |
| `CustomErrorController` | `/error` (renders `error.html`, `whitelabel` disabled) |

`GET /login` without a saved `/oauth2/authorize` request redirects to the frontend; login must start from
`/oauth2/authorize` (or the frontend Login button). Templates are `login.html`, `register.html`,
`error.html`; static assets under `static/{styles,images,fonts}`. All pages receive
`rangiffler-front.base-uri` for links back to the SPA.

### Registration

`POST /register` is `application/x-www-form-urlencoded` and needs the CSRF token of the same session (load
`GET /register` first). `model/RegistrationForm` + `validation/*` enforce:

- `username`: not blank, 3–50 chars, no whitespace (`@NoWhitespace` uses `Character.isWhitespace`)
- `password`: not blank, 3–12 chars, no whitespace
- `passwordSubmit` must equal `password` (`@EqualPasswords`, error attached to `password`)

`service/impl/UserServiceImpl.registerUser` saves the user and grants authorities `read` and `write`.
Success → HTTP 201 and the "registered" page; validation failure or duplicate username → HTTP 400 and the
same form (`Username \`x\` already exists`, mapped from `DataIntegrityViolationException`). Registration
creates nothing in `rfr-api`; the API profile is created lazily on the first authorized `Query.user`.

### Logout

1. Frontend optionally revokes the access token (`POST /oauth2/revoke`; failures do not block logout).
2. `GET /connect/logout?id_token_hint=...&post_logout_redirect_uri=http://localhost:3001/logout`.
3. `service/OidcClearCookiesLogoutHandler` clears `JSESSIONID` and `XSRF-TOKEN` on the logout response
   handler; the auth session ends.
4. Redirect to the frontend, which clears localStorage.

### Theme and CORS

- `config/ThemeCookieFilter` (`@Order(HIGHEST_PRECEDENCE)`) turns `?theme=light|dark` into the
  `rangiffler-theme` cookie (one year) used by the templates; otherwise the system color scheme applies.
- `service/cors/CorsCustomizer` allows credentials and any header/method from both
  `rangiffler-front.base-uri` (`http://localhost:3001`) and `rangiffler-auth.base-uri`
  (`http://localhost:9001`).

## Data model

- `data/UserEntity`: UUID id (`UUID default gen_random_uuid()`), unique username ≤ 50, password hash,
  `enabled`/`accountNonExpired`/`accountNonLocked`/`credentialsNonExpired`,
  `@OneToMany(EAGER, cascade ALL, orphanRemoval)` authorities with `addAuthorities(...)`.
- `data/AuthorityEntity`: id, enum `Authority {read, write}` (stored as STRING), `@ManyToOne(EAGER)` user.
- `data/repository/UserRepository`: `findByUsername`.
- `service/impl/DatabaseUserDetailsService` implements `UserDetailsService` from this table.

Flyway: `src/main/resources/db/migration/rangiffler-auth/V1__schema_init.sql`, schema `rangiffler-auth`,
`ddl-auto: none`. Tables: `user` (PK id + username) and `authority` (FK to user). OAuth authorizations,
consents and signing keys are **in-memory** and lost on restart.

## Module-specific gotchas

- Roles/authorities live in the database. Static analysis / IDE "security roles" views will only show
  `ANONYMOUS`; treat `read`/`write` in `data/Authority` and the migration as the real set.
- Chain order matters: OAuth/OIDC endpoints must be served by `@Order(1)`, otherwise the form-login chain
  intercepts them.
- If you add a public page, extend the `permitAll` matcher list in `defaultSecurityFilterChain`.
- `aud` is added by `AccessTokenCustomizer`; the API rejects tokens without `aud: rangiffler-api` (i.e. the
  id_token, whose audience is `client`).
- `GlobalExceptionHandler` (`@ControllerAdvice`) renders the `error` view; `CustomErrorController` reads the
  servlet error attributes into the same template. Keep them consistent if you change error rendering.
- No tests exist in this module (`rfr-e2e` has only a placeholder `SimpleTest`). Verify changes by running
  the server, registering a user, and completing the authorization-code flow.
