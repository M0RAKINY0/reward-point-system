package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.reward.PointBalance;
import com.rewardpoint.system.domain.wallet.WalletBalance;

import java.util.Optional;
import java.util.UUID;

public interface BalanceCachePort {

    Optional<PointBalance> getPoints(UUID userId);

    Optional<WalletBalance> getWallet(UUID userId);

    void putPoints(PointBalance balance);

    void putWallet(WalletBalance balance);

    void evict(UUID userId);
}
