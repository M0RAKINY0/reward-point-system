package com.rewardpoint.system.domain.auth;

import java.time.Instant;
import java.util.UUID;

public record RefreshToken(
        UUID id,
        UUID sessionId,
        UUID userId,
        String tokenHash,
        Instant createdAt,
        Instant expiresAt,
        Instant usedAt,
        Instant revokedAt,
        String revokeReason,
        UUID replacedById) {

    public static RefreshToken issue(
            UUID id,
            UUID sessionId,
            UUID userId,
            String tokenHash,
            Instant createdAt,
            Instant expiresAt) {
        return new RefreshToken(
                id, sessionId, userId, tokenHash, createdAt, expiresAt,
                null, null, null, null);
    }

    public boolean isActive(Instant now) {
        return usedAt == null && revokedAt == null && expiresAt.isAfter(now);
    }

    public RefreshToken markUsed(Instant now, UUID replacedById) {
        return new RefreshToken(
                id, sessionId, userId, tokenHash, createdAt, expiresAt,
                now, revokedAt, revokeReason, replacedById);
    }

    public RefreshToken revoke(Instant now, String reason) {
        return new RefreshToken(
                id, sessionId, userId, tokenHash, createdAt, expiresAt,
                usedAt, now, reason, replacedById);
    }
}
