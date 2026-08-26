package com.rewardpoint.system.domain.auth;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    @Test
    void consumedTokenCannotBeUsedAgain() {
        Instant issuedAt = Instant.parse("2026-01-01T00:00:00Z");
        RefreshToken token = RefreshToken.issue(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "hash", issuedAt, issuedAt.plusSeconds(3600));

        RefreshToken consumed = token.markUsed(issuedAt.plusSeconds(1), UUID.randomUUID());

        assertThat(token.isActive(issuedAt.plusSeconds(1))).isTrue();
        assertThat(consumed.isActive(issuedAt.plusSeconds(1))).isFalse();
        assertThat(consumed.replacedById()).isNotNull();
    }
}
