package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.outbox.OutboxEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepositoryPort {

    OutboxEvent save(OutboxEvent event);

    List<OutboxEvent> findPending(Instant now, int limit);

    void markPublished(UUID eventId, Instant publishedAt);

    void markFailed(UUID eventId, int attempts, Instant nextAttemptAt);
}
