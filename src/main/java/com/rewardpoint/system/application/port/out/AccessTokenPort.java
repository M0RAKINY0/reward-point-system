package com.rewardpoint.system.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface AccessTokenPort {

    IssuedAccessToken issue(UUID userId, UUID sessionId, Instant issuedAt);

    record IssuedAccessToken(String value, Instant expiresAt) {
    }
}
