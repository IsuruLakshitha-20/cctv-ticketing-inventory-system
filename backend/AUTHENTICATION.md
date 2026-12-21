# Authentication foundation

## Local configuration

The backend reads secrets and database connection details from environment variables. It does not contain a production secret or database password. In PowerShell, for a local PostgreSQL database:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/cctv_ticketing"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "your-local-password"
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:JWT_ISSUER = "https://cctv-ticketing.example.com"
$env:JWT_AUDIENCE = "cctv-ticketing-frontend"
$env:JWT_ACCESS_TTL_SECONDS = "900"
$env:REFRESH_TOKEN_TTL_SECONDS = "1209600"
$env:FRONTEND_ORIGIN = "http://localhost:5173"
$env:SPRING_PROFILES_ACTIVE = "local"
$env:COOKIE_SECURE = "false"
mvn "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" spring-boot:run
```

The default profile requires Secure cookies. The explicit `local` profile permits HTTP cookies for local development; insecure cookies are rejected under other profiles. `COOKIE_SAME_SITE=None` always requires Secure cookies. Set production values in the deployment secret manager. The JWT secret must be valid Base64 and decode to at least 32 random bytes. Do not reuse the test key outside tests.

For deployment, activate the `prod` profile and set non-empty `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` values. The production profile accepts only a PostgreSQL JDBC URL. A production profile cannot be combined with `local` or `test` to permit insecure cookies. Missing JWT secrets, keys shorter than 32 bytes, and the known all-zero test key in production-like profiles fail startup. Generate a fresh random key using the PowerShell command above and store it in the deployment secret manager; never commit it.

Run tests with `mvn "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" test`. Tests use an in-memory H2 database and a test-only signing key. Flyway creates the schema on startup; it seeds role names only, not users. A user provisioning workflow or team-managed seed process is still needed before login can succeed.

## API

- `GET /api/auth/csrf` sets the `XSRF-TOKEN` cookie and returns its plain token in the CORS-exposed `X-CSRF-TOKEN` response header.
- `POST /api/auth/login` accepts `{ "identifier": "email-or-username", "password": "..." }`; returns a short-lived access token and user profile, and sets the refresh cookie.
- `GET /api/auth/me` accepts `Authorization: Bearer <accessToken>` and returns the server-loaded profile.
- `POST /api/auth/refresh` requires the refresh cookie and `X-XSRF-TOKEN` header; rotates the refresh token and returns a new access token.
- `POST /api/auth/logout` requires the CSRF header; revokes the refresh token and clears the cookie.

Login errors use a generic `401` response. Invalid request bodies return `400`; missing/invalid access tokens return `401`; insufficient role or invalid CSRF returns `403`. The refresh token is stored in PostgreSQL only as a SHA-256 hash. API and JWT role names are `CLIENT`, `TECHNICIAN`, `ADMIN`, and `SUPER_ADMIN`; Spring authorities use the `ROLE_` prefix.

Login, refresh, and logout are CSRF protected using Spring Security's SPA request handling. The frontend first requests `/api/auth/csrf`, reads `X-CSRF-TOKEN`, and sends it in `X-XSRF-TOKEN`; browser requests must include credentials. The API sends canonical UI roles as `ROLE_CLIENT`, `ROLE_TECHNICIAN`, `ROLE_ADMIN`, and `ROLE_SUPER_ADMIN`; JWT claims and database values use the corresponding unprefixed names. Login throttling is process-local and limits failures per normalized identifier and per remote IP. A successful login clears both buckets. At map capacity, existing buckets remain enforced, but new buckets are not recorded to avoid a global login outage; this reduces throttling for untracked keys while saturated. Deployments with multiple backend instances or higher traffic should use a shared limiter.

JWT role claims are informational snapshots; authorization resolves the current enabled user and roles from PostgreSQL when a bearer token is used. Disabled accounts are rejected and role changes take effect on the next protected request. This adds one database-backed user/roles lookup per bearer-authenticated request; there is no authorization cache, so changes do not wait for access-token expiry and replicas see the same state.

Identifier normalization preserves the existing Java rule: `String.trim()` followed by `toLowerCase(Locale.ROOT)`. This trims leading/trailing characters U+0000 through U+0020, lowercases with Java's locale-independent Unicode rules, and does not apply Unicode NFC/NFKC normalization. Login normalizes once in Java and queries the stored normalized columns by exact value; PostgreSQL enforces uniqueness on those values. The production migration backfill uses PostgreSQL `LOWER(TRIM(...))`, so verify legacy non-ASCII identifiers and whitespace variants before applying V3.

The test profile uses a separate H2-specific migration location. H2 tests do not validate the production PostgreSQL migration path; test production V1-V3 against PostgreSQL before deployment. There is currently no registration endpoint; users must be provisioned through a trusted process.

Flyway migration V2 adds refresh-token family IDs and case-insensitive unique indexes on username and email. Reuse of any rotated token revokes the active members of that token family. Refresh and logout acquire the user row lock before locking the token to serialize those operations.
