# Operations and deployment

## Local

Run `docker compose up --build` after setting `DB_PASSWORD`, `JWT_SECRET`, and (for local HTTP only) `REFRESH_COOKIE_SECURE=false`. Redis and Redpanda are started by Compose; the application connects to the existing PostgreSQL instance on the host. Flyway validates and applies schema migrations on startup.

## Production

- Use managed PostgreSQL with automated backups, point-in-time recovery, encryption, and connection limits.
- Use managed Redis with TLS and high availability for cache and rate-limit state.
- Use a Kafka-compatible cluster with retention, replication, and consumer monitoring.
- Put an API gateway in front of the service for TLS, API keys, scopes, per-client quotas, and request size limits.
- Store only API-key hashes at the gateway. Rotate and revoke keys, use scoped access, and forward client identity headers only over a trusted private hop.
- Store `JWT_SECRET`, database credentials, and broker credentials in a secrets manager. The current access-token signer uses one HMAC secret; rotate it through a planned maintenance window or add overlapping `kid` keys before requiring zero-downtime rotation.
- Keep refresh cookies Secure, HttpOnly, SameSite Strict, and scoped to `/api/v1/auth`. A cross-site frontend must add an explicit CSRF/trusted-origin design before using `SameSite=None`.
- Run migrations as a release step before rolling application instances.
- Use a non-root container and inject database, Redis, and broker credentials from a secrets manager.

## Monitoring

Scrape `/actuator/prometheus`. The application exposes HTTP duration/status metrics through `reward.http.requests`, cache counters through `reward.cache.hits{cache=points|wallet}` and `reward.cache.misses{cache=points|wallet}`, and business/idempotency/rate-limit counters through the `reward.*` meters. Alert on 5xx rate, p95 latency, 429 rate, database pool exhaustion, Redis connection errors, cache miss spikes, outbox failure count, old pending outbox events, authentication failures, account lockouts, and refresh-token reuse detections.

Each API request also emits one `request.audit` JSON log record with the normalized operation, HTTP status, duration in milliseconds, outcome, correlation ID, and authenticated UUID when available. The audit record intentionally excludes authorization headers, cookies, passwords, request bodies, and query strings. Keep these logs in a restricted, retained security-log stream and use the correlation ID to join them with application logs.

## Failure handling

Redis is non-authoritative for cache reads and ordinary endpoint throttling: those failures fall back to database reads or permit the request. Authentication and registration throttling fail closed with 503 when Redis is unavailable to avoid turning an infrastructure outage into a brute-force window. PostgreSQL failures fail the command. Kafka failures leave the outbox row pending for retry with exponential backoff and jitter.

## Suspected credential or token theft

1. Revoke the affected session with `POST /api/v1/auth/logout-all` using a still-trusted access token, or revoke sessions administratively in PostgreSQL.
2. Treat a refresh-token reuse alert as a compromised session family. The application revokes that family automatically; the user must authenticate again.
3. Rotate gateway API keys and revoke the old key if client credentials may be exposed.
4. Rotate `JWT_SECRET` only with a coordinated deployment because the MVP has a single HMAC verification key. A future key-ring implementation should publish a new `kid`, accept the old key during overlap, then revoke the old key.
5. Preserve correlation IDs and security events for investigation without recording raw tokens, cookies, passwords, or authorization headers.
