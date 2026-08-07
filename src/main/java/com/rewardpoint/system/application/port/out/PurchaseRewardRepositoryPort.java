package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.reward.PurchaseReward;

import java.util.Optional;
import java.util.UUID;

public interface PurchaseRewardRepositoryPort {

    PurchaseReward save(PurchaseReward purchaseReward);

    Optional<PurchaseReward> findByUserIdAndPurchaseId(UUID userId, String purchaseId);
}
