package com.rewardpoint.system.domain.wallet;

import com.rewardpoint.system.domain.common.Currency;

import java.time.Instant;
import java.util.UUID;

public record WalletTransaction(
        UUID id,
        UUID userId,
        String type,
        long amountKobo,
        Currency currency,
        long balanceAfterKobo,
        String referenceType,
        String referenceId,
        String description,
        Instant createdAt) {
}
