package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.OutboxEventRepositoryPort;
import com.rewardpoint.system.domain.outbox.OutboxEvent;
import com.rewardpoint.system.infrastructure.persistence.entity.OutboxEventEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.OutboxEventJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class OutboxEventRepositoryAdapter implements OutboxEventRepositoryPort {

    private final OutboxEventJpaRepository repository;

    public OutboxEventRepositoryAdapter(OutboxEventJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public OutboxEvent save(OutboxEvent event) {
        return toDomain(repository.save(new OutboxEventEntity(
                event.id(), event.aggregateType(), event.aggregateId(), event.eventType(), event.eventVersion(),
                event.payload(), event.status(), event.attempts(), event.nextAttemptAt(), event.createdAt(),
                event.publishedAt())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OutboxEvent> findPending(Instant now, int limit) {
        return repository.findPending(now, limit).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional
    public void markPublished(UUID eventId, Instant publishedAt) {
        repository.findById(eventId).ifPresent(entity -> {
            entity.markPublished(publishedAt);
            repository.save(entity);
        });
    }

    @Override
    @Transactional
    public void markFailed(UUID eventId, int attempts, Instant nextAttemptAt) {
        repository.findById(eventId).ifPresent(entity -> {
            entity.markFailed(attempts, nextAttemptAt);
            repository.save(entity);
        });
    }

    private OutboxEvent toDomain(OutboxEventEntity entity) {
        return new OutboxEvent(entity.getId(), entity.getAggregateType(), entity.getAggregateId(), entity.getEventType(),
                entity.getEventVersion(), entity.getPayload(), entity.getStatus(), entity.getAttempts(),
                entity.getNextAttemptAt(), entity.getCreatedAt(), entity.getPublishedAt());
    }
}
