# Operations and deployment

## Local

Run `docker compose up --build` after setting `DB_PASSWORD`. Redis and Redpanda are started by Compose; the application connects to the existing PostgreSQL instance on the host. Flyway validates and applies schema migrations on startup.

## Production

- Use managed PostgreSQL with automated backups, point-in-time recovery, encryption, and connection limits.
- Use managed Redis with TLS and high availability for cache and rate-limit state.
- Use a Kafka-compatible cluster with retention, replication, and consumer monitoring.
- Put an API gateway in front of the service for TLS, API keys, scopes, per-client quotas, and request size limits.
- Run migrations as a release step before rolling application instances.
- Use a non-root container and inject database, Redis, and broker credentials from a secrets manager.

## Monitoring

Scrape `/actuator/prometheus`. Alert on 5xx rate, p95 latency, 429 rate, database pool exhaustion, Redis connection errors, outbox failure count, and old pending outbox events.

## Failure handling

Redis is non-authoritative: cache and rate-limit failures fail open to database reads or permit the request. PostgreSQL failures fail the command. Kafka failures leave the outbox row pending for retry with exponential backoff and jitter.
