package com.rewardpoint.system.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardpoint.system.application.port.out.EventPayloadPort;
import org.springframework.stereotype.Component;

@Component
public class JacksonEventPayloadAdapter implements EventPayloadPort {

    private final ObjectMapper objectMapper;

    public JacksonEventPayloadAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String serialize(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize outbox payload", exception);
        }
    }
}
