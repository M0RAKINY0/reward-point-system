package com.rewardpoint.system.domain.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record UserCredential(
        UUID userId,
        String email,
        String passwordHash,
        int failedLoginAttempts,
        Instant lockedUntil,
        Instant createdAt,
        Instant updatedAt) {

    public static UserCredential create(UUID userId, String email, String passwordHash, Clock clock) {
        Instant now = Instant.now(clock);
        return new UserCredential(userId, email, passwordHash, 0, null, now, now);
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public UserCredential recordFailedLogin(Instant now, int maxFailures, Duration lockoutDuration) {
        int attempts = lockedUntil != null && !lockedUntil.isAfter(now)
                ? 1
                : Math.addExact(failedLoginAttempts, 1);
        Instant lockUntil = attempts >= maxFailures ? now.plus(lockoutDuration) : null;
        return new UserCredential(userId, email, passwordHash, attempts, lockUntil, createdAt, now);
    }

    public UserCredential recordSuccessfulLogin(Instant now) {
        return new UserCredential(userId, email, passwordHash, 0, null, createdAt, now);
    }
}
