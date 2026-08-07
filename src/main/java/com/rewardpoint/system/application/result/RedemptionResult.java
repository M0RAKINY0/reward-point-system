package com.rewardpoint.system.application.result;

import com.rewardpoint.system.domain.wallet.Redemption;

public record RedemptionResult(Redemption redemption, boolean replayed) {
}
