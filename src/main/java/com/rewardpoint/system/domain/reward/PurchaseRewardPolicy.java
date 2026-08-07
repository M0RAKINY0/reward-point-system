package com.rewardpoint.system.domain.reward;

import com.rewardpoint.system.domain.common.Currency;
import com.rewardpoint.system.domain.common.DomainRuleException;

public class PurchaseRewardPolicy implements RewardPolicy {

    private final long amountKoboPerPoint;

    public PurchaseRewardPolicy(long amountKoboPerPoint) {
        if (amountKoboPerPoint <= 0) {
            throw new IllegalArgumentException("amountKoboPerPoint must be positive");
        }
        this.amountKoboPerPoint = amountKoboPerPoint;
    }

    @Override
    public RewardCalculation calculate(long amountKobo, String currency) {
        if (amountKobo <= 0) {
            throw new DomainRuleException("INVALID_PURCHASE_AMOUNT", "Purchase amount must be greater than zero");
        }
        if (!Currency.NGN.name().equalsIgnoreCase(currency)) {
            throw new DomainRuleException("UNSUPPORTED_CURRENCY", "Only NGN purchases are supported");
        }
        return new RewardCalculation(amountKobo / amountKoboPerPoint, amountKobo % amountKoboPerPoint);
    }
}
