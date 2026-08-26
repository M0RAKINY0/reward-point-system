package com.rewardpoint.system.infrastructure.observability;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RewardMetricsTest {

    @Test
    void recordsTaggedCacheHitsAndMisses() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RewardMetrics metrics = new RewardMetrics(registry);

        metrics.cacheHit("points");
        metrics.cacheMiss("points");
        metrics.cacheHit("wallet");

        assertThat(registry.get("reward.cache.hits").tag("cache", "points").counter().count())
                .isEqualTo(1);
        assertThat(registry.get("reward.cache.misses").tag("cache", "points").counter().count())
                .isEqualTo(1);
        assertThat(registry.get("reward.cache.hits").tag("cache", "wallet").counter().count())
                .isEqualTo(1);
    }
}
