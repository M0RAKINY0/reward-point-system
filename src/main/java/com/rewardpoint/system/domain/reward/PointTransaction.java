package com.rewardpoint.system.domain.reward;

import java.time.Instant;
import java.util.UUID;

public record PointTransaction(
        UUID id,
        UUID userId,
        String type,
        long pointsDelta,
        long balanceAfter,
        String referenceType,
        String referenceId,
        String description,
        Instant createdAt) {
}
