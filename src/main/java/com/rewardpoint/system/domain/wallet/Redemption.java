package com.rewardpoint.system.domain.wallet;

import com.rewardpoint.system.domain.common.Currency;

import java.time.Instant;
import java.util.UUID;

public record Redemption(
        UUID id,
        UUID userId,
        String idempotencyKey,
        long points,
        long amountKobo,
        Currency currency,
        String status,
        long pointBalanceAfter,
        long walletBalanceAfterKobo,
        Instant createdAt) {
}
