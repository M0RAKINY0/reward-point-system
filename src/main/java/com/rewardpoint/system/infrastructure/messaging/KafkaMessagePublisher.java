package com.rewardpoint.system.infrastructure.messaging;

import com.rewardpoint.system.application.port.out.MessagePublisherPort;
import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.domain.outbox.OutboxEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(prefix = "reward.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaMessagePublisher implements MessagePublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RewardProperties properties;

    public KafkaMessagePublisher(KafkaTemplate<String, String> kafkaTemplate, RewardProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    @Override
    public void publish(OutboxEvent event) {
        try {
            kafkaTemplate.send(properties.getMessaging().getTopic(), event.aggregateId().toString(), event.payload())
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to publish outbox event " + event.id(), exception);
        }
    }
}
