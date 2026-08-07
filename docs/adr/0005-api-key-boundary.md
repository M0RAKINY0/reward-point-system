# ADR 0005: API keys at the gateway

## Decision

Keep API-key issuance, hashing, scopes, rotation, revocation, and TLS termination at the API gateway for the unauthenticated MVP application.

## Consequence

The standalone service is suitable for local demonstrations but must not be exposed directly to untrusted clients in production. The gateway is the trust boundary.
