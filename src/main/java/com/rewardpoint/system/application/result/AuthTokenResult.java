package com.rewardpoint.system.application.result;

import java.time.Instant;
import java.util.UUID;

public record AuthTokenResult(
        UUID userId,
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt) {
}
