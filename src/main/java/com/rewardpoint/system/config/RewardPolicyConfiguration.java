package com.rewardpoint.system.config;

import com.rewardpoint.system.domain.reward.PurchaseRewardPolicy;
import com.rewardpoint.system.domain.reward.RewardPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RewardPolicyConfiguration {

    @Bean
    RewardPolicy rewardPolicy(RewardProperties properties) {
        return new PurchaseRewardPolicy(properties.getPolicy().getAmountKoboPerPoint());
    }
}
