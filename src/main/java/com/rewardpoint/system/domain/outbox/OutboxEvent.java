package com.rewardpoint.system.domain.outbox;

import java.time.Instant;
import java.util.UUID;

public record OutboxEvent(
        UUID id,
        String aggregateType,
        UUID aggregateId,
        String eventType,
        int eventVersion,
        String payload,
        String status,
        int attempts,
        Instant nextAttemptAt,
        Instant createdAt,
        Instant publishedAt) {

    public static OutboxEvent pending(
            String aggregateType,
            UUID aggregateId,
            String eventType,
            int eventVersion,
            String payload,
            Instant createdAt) {
        return new OutboxEvent(
                UUID.randomUUID(), aggregateType, aggregateId, eventType, eventVersion,
                payload, "PENDING", 0, createdAt, createdAt, null);
    }
}
