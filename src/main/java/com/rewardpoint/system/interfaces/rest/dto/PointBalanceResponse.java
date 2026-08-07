package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.domain.reward.PointBalance;

import java.util.UUID;

public record PointBalanceResponse(UUID userId, long availablePoints) {

    public static PointBalanceResponse from(PointBalance balance) {
        return new PointBalanceResponse(balance.userId(), balance.availablePoints());
    }
}
