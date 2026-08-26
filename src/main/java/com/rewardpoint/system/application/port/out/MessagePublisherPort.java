package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.outbox.OutboxEvent;

public interface MessagePublisherPort {

    void publish(OutboxEvent event);
}
