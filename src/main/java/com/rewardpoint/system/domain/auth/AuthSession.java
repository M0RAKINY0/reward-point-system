package com.rewardpoint.system.domain.auth;

import java.time.Instant;
import java.util.UUID;

public record AuthSession(
        UUID id,
        UUID userId,
        Instant createdAt,
        Instant expiresAt,
        Instant lastSeenAt,
        Instant revokedAt,
        String revokeReason,
        String userAgent,
        String ipAddress) {

    public static AuthSession start(
            UUID userId,
            Instant createdAt,
            Instant expiresAt,
            String userAgent,
            String ipAddress) {
        return new AuthSession(
                UUID.randomUUID(), userId, createdAt, expiresAt, createdAt,
                null, null, userAgent, ipAddress);
    }

    public boolean isActive(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    public AuthSession touch(Instant now) {
        return new AuthSession(
                id, userId, createdAt, expiresAt, now, revokedAt, revokeReason, userAgent, ipAddress);
    }

    public AuthSession revoke(Instant now, String reason) {
        if (revokedAt != null) {
            return this;
        }
        return new AuthSession(
                id, userId, createdAt, expiresAt, lastSeenAt, now, reason, userAgent, ipAddress);
    }
}
