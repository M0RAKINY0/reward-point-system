package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.domain.user.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String displayName, String status, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.id(), user.displayName(), user.status(), user.createdAt());
    }
}
