package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.domain.wallet.WalletBalance;

import java.util.UUID;

public record WalletBalanceResponse(UUID userId, String currency, long balanceKobo) {

    public static WalletBalanceResponse from(WalletBalance balance) {
        return new WalletBalanceResponse(balance.userId(), balance.currency().name(), balance.balanceKobo());
    }
}
