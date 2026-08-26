package com.rewardpoint.system.domain.user;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public record User(UUID id, String displayName, String status, Instant createdAt) {

    public static User create(String displayName, Clock clock) {
        return new User(UUID.randomUUID(), displayName, "ACTIVE", Instant.now(clock));
    }
}
