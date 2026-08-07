package com.rewardpoint.system.domain.wallet;

import com.rewardpoint.system.domain.common.Currency;

import java.util.UUID;

public record WalletAccount(UUID userId, Currency currency, long balanceKobo) {

    public WalletAccount credit(long amountKobo) {
        if (amountKobo < 0) {
            throw new IllegalArgumentException("Wallet credit cannot be negative");
        }
        return new WalletAccount(userId, currency, Math.addExact(balanceKobo, amountKobo));
    }
}
