package com.rewardpoint.system.domain.reward;

public interface RewardPolicy {

    RewardCalculation calculate(long amountKobo, String currency);
}
