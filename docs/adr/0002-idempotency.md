# ADR 0002: Command idempotency

## Decision

Use the purchase ID as the purchase command idempotency key. Require `Idempotency-Key` for redemptions. Store the original command result and enforce unique database constraints per user.

## Consequence

Retries are safe. Reusing a key with different input returns `409 Conflict` and never changes balances.
