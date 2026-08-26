package com.rewardpoint.system.domain.wallet;

import com.rewardpoint.system.domain.common.Currency;

import java.util.UUID;

public record WalletBalance(UUID userId, Currency currency, long balanceKobo) {
}
