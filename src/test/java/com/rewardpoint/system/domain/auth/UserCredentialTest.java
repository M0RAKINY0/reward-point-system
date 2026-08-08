package com.rewardpoint.system.domain.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserCredentialTest {

    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);

    @Test
    void locksAfterConfiguredNumberOfFailedAttempts() {
        UserCredential credential = UserCredential.create(
                UUID.randomUUID(), "user@example.test", "hash", clock);

        for (int attempt = 0; attempt < 5; attempt++) {
            credential = credential.recordFailedLogin(now, 5, Duration.ofMinutes(15));
        }

        assertThat(credential.failedLoginAttempts()).isEqualTo(5);
        assertThat(credential.isLocked(now.plusSeconds(1))).isTrue();
    }

    @Test
    void successfulLoginClearsFailuresAndLock() {
        UserCredential credential = UserCredential.create(
                        UUID.randomUUID(), "user@example.test", "hash", clock)
                .recordFailedLogin(now, 5, Duration.ofMinutes(15))
                .recordSuccessfulLogin(now.plusSeconds(1));

        assertThat(credential.failedLoginAttempts()).isZero();
        assertThat(credential.lockedUntil()).isNull();
    }
}
