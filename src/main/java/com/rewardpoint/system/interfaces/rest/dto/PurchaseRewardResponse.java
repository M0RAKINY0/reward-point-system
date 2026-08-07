package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.application.result.PurchaseRewardResult;

import java.time.Instant;
import java.util.UUID;

public record PurchaseRewardResponse(
        UUID rewardId,
        UUID userId,
        String purchaseId,
        long amountKobo,
        String currency,
        long pointsAwarded,
        long pointsBalance,
        Instant createdAt,
        boolean replayed) {

    public static PurchaseRewardResponse from(PurchaseRewardResult result) {
        var reward = result.reward();
        return new PurchaseRewardResponse(reward.id(), reward.userId(), reward.purchaseId(), reward.amountKobo(),
                reward.currency().name(), reward.pointsAwarded(), reward.pointsBalanceAfter(), reward.createdAt(),
                result.replayed());
    }
}
