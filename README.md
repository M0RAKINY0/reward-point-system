# Reward Point System

Production-minded Spring Boot modular monolith for earning reward points from purchases and redeeming points into an internal NGN wallet.

## Core rules

- Purchase amounts are integer kobo.
- Every completed NGN 100 awards 1 point.
- Every point redeems for 1 kobo, so 100 points credits NGN 1.
- Redemptions require at least 100 points.
- A purchase ID is idempotent per user.
- Redemptions require an `Idempotency-Key` header.
- Point and wallet balances are changed in one PostgreSQL transaction.

## Architecture

The application is organized as a modular monolith:

- `domain`: reward policy, balances, ledgers, authentication sessions, and security invariants.
- `application`: use cases and output ports.
- `infrastructure`: PostgreSQL/JPA, Redis, Kafka/Redpanda, outbox, security, metrics, and web filters.
- `interfaces`: REST controllers, DTOs, validation, and error handling.

PostgreSQL is the source of truth. Redis is a cache and distributed rate limiter. Kafka-compatible messaging is fed by a transactional outbox, so business transactions do not depend on broker availability.

## Authentication and authorization

Registration is `POST /api/v1/users`; it requires a unique email and a password of 12-128 characters. Login returns a short-lived 10-minute bearer access token. The refresh token is never returned in JSON: it is an opaque, 256-bit random value stored only as a hash in PostgreSQL and delivered in an HttpOnly cookie.

The refresh cookie is Secure and SameSite Strict by default. Each refresh rotates the token. Reusing an already-rotated token is treated as refresh-token theft: the entire authentication session is revoked and the previously issued access token stops working. `POST /api/v1/auth/logout-all` revokes every session for the authenticated user. Passwords use BCrypt and repeated failures trigger an account lockout.

All user, purchase, points, redemption, and wallet endpoints require a bearer token whose subject owns the `{userId}` in the URL. The standalone service does not issue API keys; production API-key issuance, hashing, scopes, rotation, revocation, and client quotas belong at the API gateway.

## Local setup

Requirements: Java 17, Maven (or the Maven wrapper), PostgreSQL, Docker Desktop, and Git. PostgreSQL is expected to be available outside Docker; Compose does not start a database container.

For local HTTP testing, Secure cookies must be disabled because the API is served over HTTP. Generate a development JWT secret, set the database variables, and start the app plus Redis/Redpanda:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:REFRESH_COOKIE_SECURE = "false"
$env:DB_URL = "jdbc:postgresql://host.docker.internal:5432/rewardpoints"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-local-postgres-password"
docker compose up --build
```

The application connects to PostgreSQL on the host at `host.docker.internal:5432` by default. Override `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` when needed. Flyway applies the authentication schema migration on startup.

The API runs at `http://localhost:8080`. Health and metrics are available at:

- `GET /actuator/health`
- `GET /actuator/health/readiness`
- `GET /actuator/prometheus`

The OpenAPI contract is in [`src/main/resources/openapi.yaml`](src/main/resources/openapi.yaml).

## Example flow

Register a user:

```powershell
$registration = curl.exe -s -X POST http://localhost:8080/api/v1/users `
  -H "Content-Type: application/json" `
  -d '{"displayName":"Ada Lovelace","email":"ada@example.test","password":"CorrectHorseBattery1"}' | ConvertFrom-Json
$userId = $registration.id
```

Log in and persist the refresh cookie. The response contains the access token; the cookie file contains the refresh token and should be treated as a secret:

```powershell
$login = curl.exe -s -c cookies.txt -X POST http://localhost:8080/api/v1/auth/login `
  -H "Content-Type: application/json" `
  -d '{"email":"ada@example.test","password":"CorrectHorseBattery1"}' | ConvertFrom-Json
$accessToken = $login.accessToken
```

Award points from a NGN 10,000 purchase (1,000,000 kobo):

```powershell
curl.exe -s -X POST "http://localhost:8080/api/v1/users/$userId/purchases" `
  -H "Authorization: Bearer $accessToken" `
  -H "Content-Type: application/json" `
  -d '{"purchaseId":"purchase-001","amountKobo":1000000,"currency":"NGN"}'
```

Redeem 100 points into NGN 1:

```powershell
curl.exe -s -X POST "http://localhost:8080/api/v1/users/$userId/redemptions" `
  -H "Authorization: Bearer $accessToken" `
  -H "Idempotency-Key: redemption-001" `
  -H "Content-Type: application/json" `
  -d '{"points":100}'
```

Rotate the refresh token when the access token expires:

```powershell
curl.exe -s -b cookies.txt -c cookies.txt -X POST http://localhost:8080/api/v1/auth/refresh
```

## Configuration

Important deployment variables include:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `KAFKA_BOOTSTRAP_SERVERS`
- `JWT_SECRET` (required; base64 that decodes to at least 32 random bytes)
- `REFRESH_COOKIE_SECURE` (true in production; false only for local HTTP)
- `REFRESH_COOKIE_SAME_SITE` (Strict by default; changing to None requires an explicit CSRF design)
- `REWARD_AMOUNT_KOBO_PER_POINT`
- `REWARD_MINIMUM_REDEMPTION_POINTS`
- `REWARD_LOGIN_RATE_LIMIT`, `REWARD_REGISTRATION_RATE_LIMIT`
- `REWARD_MESSAGING_ENABLED`, `OUTBOX_PUBLISHER_ENABLED`

Authentication and registration rate limits fail closed if Redis is unavailable. Non-authentication rate-limit and cache failures are non-authoritative and are allowed to fall back to the database/request path.

## API management and security

Terminate TLS at the gateway, validate and scope API keys there, store only key hashes, support rotation and revocation, and forward only trusted client identity headers. Do not log passwords, access tokens, refresh tokens, cookies, or complete request bodies. Rotate `JWT_SECRET` through a secrets manager; this MVP uses one HMAC key, so a zero-downtime key-overlap rotation requires a future `kid`/multi-key decoder change. Revoke sessions after suspected compromise.

The service is stateless at the HTTP layer and does not use server-side Spring sessions. Access-token requests use the `Authorization` header, while the refresh cookie is restricted to `/api/v1/auth`. CSRF is disabled for the bearer-token API because browser cookies are not used for business commands and the refresh cookie is SameSite Strict; if a cross-site browser client is introduced, add CSRF protection or a trusted-origin/double-submit-token design before changing the cookie policy.

## Testing

```powershell
./mvnw test
./mvnw verify
```

Integration tests use the PostgreSQL instance configured by `TEST_DB_URL`, `TEST_DB_USERNAME`, and `TEST_DB_PASSWORD`. They apply Flyway migrations and include concurrent redemption and refresh-token-reuse coverage. The repository should be run with Java 17; Docker is used only as an optional Maven/JDK runner when Java/Maven are not installed locally, never as the database.

## Production deployment

Use managed PostgreSQL with automated backups and point-in-time recovery, managed Redis with TLS and high availability, and a replicated Kafka-compatible cluster. Store credentials and `JWT_SECRET` in a secrets manager, run Flyway migrations as a release step, deploy non-root containers behind an API gateway, and use rolling releases. Alert on authentication failures and lockouts, refresh-token reuse detections, 5xx rate, p95 latency, 429 rate, database pool exhaustion, Redis failures, and old pending outbox events.
