package com.rewardpoint.system.application.result;

import com.rewardpoint.system.domain.reward.PurchaseReward;

public record PurchaseRewardResult(PurchaseReward reward, boolean replayed) {
}
