package com.rewardpoint.system.infrastructure.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class RewardMetrics {

    private final MeterRegistry registry;
    private final Counter pointsEarned;
    private final Counter pointsRedeemed;
    private final Counter walletCredits;
    private final Counter idempotencyReplays;
    private final Counter rateLimited;
    private final Counter outboxPublished;
    private final Counter outboxFailed;

    public RewardMetrics(MeterRegistry registry) {
        this.registry = registry;
        pointsEarned = Counter.builder("reward.points.earned")
                .description("Points awarded through qualifying purchases")
                .register(registry);
        pointsRedeemed = Counter.builder("reward.points.redeemed")
                .description("Points redeemed into wallet credit")
                .register(registry);
        walletCredits = Counter.builder("reward.wallet.credits")
                .description("Kobo credited to virtual wallets")
                .register(registry);
        idempotencyReplays = Counter.builder("reward.idempotency.replays")
                .description("Commands served from an idempotent replay")
                .register(registry);
        rateLimited = Counter.builder("reward.rate_limited.requests")
                .description("Requests rejected by the application rate limiter")
                .register(registry);
        outboxPublished = Counter.builder("reward.outbox.published")
                .description("Outbox events published successfully")
                .register(registry);
        outboxFailed = Counter.builder("reward.outbox.failed")
                .description("Outbox publish attempts that failed")
                .register(registry);
    }

    public void pointsEarned(long points) {
        pointsEarned.increment(points);
    }

    public void pointsRedeemed(long points) {
        pointsRedeemed.increment(points);
    }

    public void walletCredited(long amountKobo) {
        walletCredits.increment(amountKobo);
    }

    public void idempotencyReplay() {
        idempotencyReplays.increment();
    }

    public void rateLimited() {
        rateLimited.increment();
    }

    public void outboxPublished() {
        outboxPublished.increment();
    }

    public void outboxFailed() {
        outboxFailed.increment();
    }

    public void cacheHit(String cacheName) {
        cacheCounter("reward.cache.hits", cacheName).increment();
    }

    public void cacheMiss(String cacheName) {
        cacheCounter("reward.cache.misses", cacheName).increment();
    }

    private Counter cacheCounter(String name, String cacheName) {
        return Counter.builder(name)
                .description("Balance cache " + (name.endsWith("hits") ? "hits" : "misses"))
                .tag("cache", cacheName)
                .register(registry);
    }
}
