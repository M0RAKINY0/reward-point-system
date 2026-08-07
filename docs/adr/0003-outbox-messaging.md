# ADR 0003: Transactional outbox

## Decision

Write integration events to PostgreSQL in the same transaction as business changes. A scheduled publisher sends pending rows to Kafka/Redpanda.

## Rationale

This prevents a successful database transaction from losing its event because the broker was unavailable.

## Consequence

Delivery is at least once. Consumers must deduplicate event IDs, and operations must monitor the pending outbox age.
