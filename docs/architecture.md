# Architecture

The service is a modular monolith with clean architecture boundaries. The domain and application packages do not depend on Spring Data, HTTP, Redis, or Kafka. Infrastructure implements output ports, while REST controllers translate HTTP requests into application commands.

```text
REST controllers / filters
          |
          v
Application use cases
          |
          v
Domain policy, balances, ledgers
          |
          v
Output ports
   |       |       |
Postgres  Redis   Outbox -> Kafka/Redpanda
```

PostgreSQL is authoritative for balances and immutable ledger rows. Commands acquire the point account row with a pessimistic lock, update point and wallet accounts in one transaction, write ledger entries, and persist outbox events before commit.

The outbox publisher is deliberately at-least-once. Consumers must deduplicate by event ID. Broker failure does not roll back a successful reward or redemption; it delays integration delivery and increases the outbox failure metric.
