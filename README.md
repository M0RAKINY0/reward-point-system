# Reward Point System

Production-minded Spring Boot modular monolith for earning reward points from purchases and redeeming points into an internal NGN wallet.

## Core rules

- Purchase amounts are integer kobo.
- Every completed ₦100 awards 1 point.
- Every point redeems for 1 kobo, so 100 points credits ₦1.
- Redemptions require at least 100 points.
- A purchase ID is idempotent per user.
- Redemptions require an `Idempotency-Key` header.
- Point and wallet balances are changed in one database transaction.

## Architecture

The application is organized as a modular monolith:

- `domain`: reward policy, balances, ledgers, and business invariants.
- `application`: use cases and output ports.
- `infrastructure`: PostgreSQL/JPA, Redis, Kafka/Redpanda, outbox, metrics, and web filters.
- `interfaces`: REST controllers, DTOs, validation, and error handling.

PostgreSQL is the source of truth. Redis is a cache and distributed rate limiter. Kafka-compatible messaging is fed by a transactional outbox, so business transactions do not depend on broker availability.

## Local setup

Requirements: Java 17, PostgreSQL, Docker Desktop, and Git. PostgreSQL is expected to be available outside Docker.

```powershell
$env:DB_PASSWORD = "your-local-postgres-password"
docker compose up --build
```

Docker Compose starts the application, Redis, and Redpanda. The application connects to PostgreSQL on the host at `host.docker.internal:5432` by default. Override `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` when needed.

The API runs at `http://localhost:8080`. Health and metrics are available at:

- `GET /actuator/health`
- `GET /actuator/health/readiness`
- `GET /actuator/prometheus`

The OpenAPI contract is in [`src/main/resources/openapi.yaml`](src/main/resources/openapi.yaml).

## Example flow

Create a user:

```powershell
$user = Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/users `
  -ContentType application/json `
  -Body '{"displayName":"Ada Lovelace"}'
```

Award points from a ₦10,000 purchase (1,000,000 kobo):

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/users/$($user.id)/purchases" `
  -ContentType application/json `
  -Body '{"purchaseId":"purchase-001","amountKobo":1000000,"currency":"NGN"}'
```

Redeem 100 points into ₦1:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/users/$($user.id)/redemptions" `
  -Headers @{ "Idempotency-Key" = "redemption-001" } `
  -ContentType application/json `
  -Body '{"points":100}'
```

## Configuration

The service uses environment variables for deployment configuration. Important variables include:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `KAFKA_BOOTSTRAP_SERVERS`
- `REWARD_AMOUNT_KOBO_PER_POINT`
- `REWARD_MINIMUM_REDEMPTION_POINTS`
- `REWARD_MESSAGING_ENABLED`
- `OUTBOX_PUBLISHER_ENABLED`

## API management

The standalone MVP does not authenticate users. In production, deploy it behind an API gateway that provides TLS, API-key issuance, hashed key storage, scopes, rotation, revocation, and gateway-level per-key limits. The application provides a defensive per-IP Redis rate limiter and propagates `X-Correlation-ID` for tracing.

## Testing

```powershell
./mvnw test
./mvnw verify
```

Integration tests use the PostgreSQL instance configured by `TEST_DB_URL`, `TEST_DB_USERNAME`, and `TEST_DB_PASSWORD`. The current repository should be run with Java 17; CI uses the Maven wrapper and a Temurin 17 runtime. Docker is not used for the database.

## Production deployment

Use managed PostgreSQL, Redis, and Kafka-compatible infrastructure. Store credentials in a secrets manager, run Flyway migrations as part of the release, deploy non-root containers behind a gateway, and alert on HTTP error rate, latency, rate-limit spikes, Redis failures, and outbox backlog.
