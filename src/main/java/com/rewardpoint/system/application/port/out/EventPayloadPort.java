package com.rewardpoint.system.application.port.out;

public interface EventPayloadPort {

    String serialize(Object payload);
}
