package com.rewardpoint.system.domain.reward;

import com.rewardpoint.system.domain.common.DomainRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PurchaseRewardPolicyTest {

    private final PurchaseRewardPolicy policy = new PurchaseRewardPolicy(10_000);

    @Test
    void awardsOnePointPerCompletedHundredNaira() {
        RewardCalculation calculation = policy.calculate(1_025_000, "NGN");

        assertThat(calculation.pointsAwarded()).isEqualTo(102);
        assertThat(calculation.remainderKobo()).isEqualTo(5_000);
    }

    @Test
    void rejectsUnsupportedCurrency() {
        assertThatThrownBy(() -> policy.calculate(10_000, "USD"))
                .isInstanceOf(DomainRuleException.class)
                .hasMessageContaining("Only NGN");
    }

    @Test
    void rejectsNonPositivePurchase() {
        assertThatThrownBy(() -> policy.calculate(0, "NGN"))
                .isInstanceOf(DomainRuleException.class)
                .hasMessageContaining("greater than zero");
    }
}
