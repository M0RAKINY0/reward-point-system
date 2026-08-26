package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.application.result.AuthTokenResult;

import java.time.Instant;
import java.util.UUID;

public record AccessTokenResponse(
        UUID userId,
        String accessToken,
        String tokenType,
        Instant expiresAt) {

    public static AccessTokenResponse from(AuthTokenResult result) {
        return new AccessTokenResponse(
                result.userId(), result.accessToken(), "Bearer", result.accessTokenExpiresAt());
    }
}
