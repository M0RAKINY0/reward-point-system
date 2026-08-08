# Architecture

The service is a modular monolith with clean architecture boundaries. The domain and application packages do not depend on Spring Data, HTTP, Redis, or Kafka. Infrastructure implements output ports, while REST controllers translate HTTP requests into application commands.

```text
REST controllers / security filters
          |
          v
Authentication and authorization
          |
          v
Application use cases
          |
          v
Domain policy, balances, ledgers
          |
          v
Output ports
   |       |       |        |
Postgres  Redis   Outbox -> Kafka/Redpanda
     |
     +-- credentials, sessions, hashed refresh-token families
```

PostgreSQL is authoritative for balances and immutable ledger rows. Commands acquire the point account row with a pessimistic lock, update point and wallet accounts in one transaction, write ledger entries, and persist outbox events before commit.

The outbox publisher is deliberately at-least-once. Consumers must deduplicate by event ID. Broker failure does not roll back a successful reward or redemption; it delays integration delivery and increases the outbox failure metric.

Authentication uses short-lived HMAC-signed access tokens plus server-tracked sessions. Each session owns a one-time refresh-token chain. Raw refresh values are random opaque secrets and are never persisted; only SHA-256 hashes are stored. A rotated token can be used once. Reuse of a consumed token revokes the session family, and every authenticated request checks the session record so access tokens stop working after revocation. Controllers enforce user ownership with method security, while API-key authentication remains a gateway concern.
