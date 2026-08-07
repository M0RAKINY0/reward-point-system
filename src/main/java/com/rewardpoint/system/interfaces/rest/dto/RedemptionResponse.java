package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.application.result.RedemptionResult;

import java.time.Instant;
import java.util.UUID;

public record RedemptionResponse(
        UUID redemptionId,
        UUID userId,
        long pointsRedeemed,
        long amountKobo,
        String currency,
        String status,
        long pointsBalance,
        long walletBalanceKobo,
        Instant createdAt,
        boolean replayed) {

    public static RedemptionResponse from(RedemptionResult result) {
        var redemption = result.redemption();
        return new RedemptionResponse(redemption.id(), redemption.userId(), redemption.points(),
                redemption.amountKobo(), redemption.currency().name(), redemption.status(),
                redemption.pointBalanceAfter(), redemption.walletBalanceAfterKobo(), redemption.createdAt(),
                result.replayed());
    }
}
