# ADR 0004: Redis responsibilities

## Decision

Use Redis for short-lived balance cache entries and distributed per-IP rate-limit counters. PostgreSQL remains the source of truth.

## Consequence

Cache misses are safe. Redis outages reduce performance and remove defensive rate limiting but do not corrupt balances.
