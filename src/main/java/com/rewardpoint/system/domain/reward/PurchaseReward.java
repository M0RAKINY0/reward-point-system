package com.rewardpoint.system.domain.reward;

import com.rewardpoint.system.domain.common.Currency;

import java.time.Instant;
import java.util.UUID;

public record PurchaseReward(
        UUID id,
        UUID userId,
        String purchaseId,
        long amountKobo,
        Currency currency,
        long pointsAwarded,
        long pointsBalanceAfter,
        Instant createdAt) {
}
