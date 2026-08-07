# ADR 0001: Ledger plus current balance

## Decision

Store immutable point and wallet ledger rows alongside current account balances.

## Rationale

Ledger rows provide auditability and history. Current balances make reads efficient. Every balance mutation and ledger insertion occurs in the same database transaction.

## Consequence

Repair tooling must reconcile balances against ledger history. Ledger rows must never be updated or deleted during normal operation.
