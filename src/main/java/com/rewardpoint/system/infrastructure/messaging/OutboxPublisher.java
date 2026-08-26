package com.rewardpoint.system.infrastructure.messaging;

import com.rewardpoint.system.application.port.out.MessagePublisherPort;
import com.rewardpoint.system.application.port.out.OutboxEventRepositoryPort;
import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.infrastructure.observability.RewardMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Component
@ConditionalOnProperty(prefix = "reward.outbox", name = "publisher-enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnProperty(prefix = "reward.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepositoryPort outboxRepository;
    private final MessagePublisherPort messagePublisher;
    private final RewardProperties properties;
    private final RewardMetrics metrics;

    public OutboxPublisher(OutboxEventRepositoryPort outboxRepository,
                           MessagePublisherPort messagePublisher,
                           RewardProperties properties,
                           RewardMetrics metrics) {
        this.outboxRepository = outboxRepository;
        this.messagePublisher = messagePublisher;
        this.properties = properties;
        this.metrics = metrics;
    }

    @Scheduled(fixedDelayString = "${REWARD_OUTBOX_PUBLISH_DELAY_MS:5000}")
    public void publishPending() {
        Instant now = Instant.now();
        for (var event : outboxRepository.findPending(now, properties.getOutbox().getBatchSize())) {
            try {
                messagePublisher.publish(event);
                outboxRepository.markPublished(event.id(), Instant.now());
                metrics.outboxPublished();
            } catch (RuntimeException exception) {
                int attempts = event.attempts() + 1;
                long backoffSeconds = Math.min(300, 1L << Math.min(attempts, 8));
                Instant nextAttempt = Instant.now().plusSeconds(backoffSeconds + ThreadLocalRandom.current().nextLong(0, 2));
                outboxRepository.markFailed(event.id(), attempts, nextAttempt);
                metrics.outboxFailed();
                log.warn("Outbox publish failed eventId={} attempt={} nextAttemptAt={}", event.id(), attempts, nextAttempt, exception);
            }
        }
    }
}
