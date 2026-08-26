package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.domain.wallet.WalletTransaction;

import java.time.Instant;
import java.util.UUID;

public record WalletTransactionResponse(
        UUID id,
        String type,
        long amountKobo,
        String currency,
        long balanceAfterKobo,
        String referenceType,
        String referenceId,
        String description,
        Instant createdAt) {

    public static WalletTransactionResponse from(WalletTransaction transaction) {
        return new WalletTransactionResponse(transaction.id(), transaction.type(), transaction.amountKobo(),
                transaction.currency().name(), transaction.balanceAfterKobo(), transaction.referenceType(),
                transaction.referenceId(), transaction.description(), transaction.createdAt());
    }
}
