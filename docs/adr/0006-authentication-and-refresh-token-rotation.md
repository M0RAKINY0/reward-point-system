# ADR 0006: Authentication and refresh-token rotation

## Status

Accepted

## Context

The reward and wallet endpoints change or expose user-owned financial state. They need authentication, user ownership checks, revocation, and a response to refresh-token theft without storing bearer secrets in the database.

## Decision

- Use BCrypt password hashes in `user_credentials`.
- Issue 10-minute HMAC-signed bearer access tokens with the user ID and server-side session ID as claims.
- Track authentication sessions in PostgreSQL so logout, logout-all, lockout, and theft response take effect before access-token expiry.
- Generate 256-bit opaque refresh tokens, store only SHA-256 hashes, and deliver the raw value in an HttpOnly, Secure, SameSite Strict cookie scoped to `/api/v1/auth`.
- Rotate the refresh token on every successful refresh. Mark the previous token used and link it to its replacement.
- If a consumed, revoked, expired, or family-invalid token is presented, revoke its session family and return a generic 401 response. Do not reveal whether an email, password, or token exists.
- Apply method-level ownership checks to every `{userId}` endpoint.
- Keep API keys, client scopes, and key lifecycle at the API gateway.

## Consequences

The database is consulted for each authenticated request to make revocation effective immediately. Refresh-token theft is detectable and terminates the affected session family, but the user must log in again. The current MVP has one HMAC key; zero-downtime signing-key rotation requires a future multi-key/`kid` decoder. SameSite Strict is safe for same-site clients; a cross-site browser client must add CSRF protection before changing that policy.
