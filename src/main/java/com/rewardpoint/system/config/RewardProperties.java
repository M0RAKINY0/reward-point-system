package com.rewardpoint.system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "reward")
public class RewardProperties {

    private final Policy policy = new Policy();
    private final Cache cache = new Cache();
    private final RateLimit rateLimit = new RateLimit();
    private final Outbox outbox = new Outbox();
    private final Messaging messaging = new Messaging();

    public Policy getPolicy() {
        return policy;
    }

    public Cache getCache() {
        return cache;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public Outbox getOutbox() {
        return outbox;
    }

    public Messaging getMessaging() {
        return messaging;
    }

    public static class Policy {
        private long amountKoboPerPoint = 10_000;
        private long redemptionKoboPerPoint = 1;
        private long minimumRedemptionPoints = 100;

        public long getAmountKoboPerPoint() {
            return amountKoboPerPoint;
        }

        public void setAmountKoboPerPoint(long amountKoboPerPoint) {
            this.amountKoboPerPoint = amountKoboPerPoint;
        }

        public long getRedemptionKoboPerPoint() {
            return redemptionKoboPerPoint;
        }

        public void setRedemptionKoboPerPoint(long redemptionKoboPerPoint) {
            this.redemptionKoboPerPoint = redemptionKoboPerPoint;
        }

        public long getMinimumRedemptionPoints() {
            return minimumRedemptionPoints;
        }

        public void setMinimumRedemptionPoints(long minimumRedemptionPoints) {
            this.minimumRedemptionPoints = minimumRedemptionPoints;
        }
    }

    public static class Cache {
        private Duration ttl = Duration.ofSeconds(30);

        public Duration getTtl() {
            return ttl;
        }

        public void setTtl(Duration ttl) {
            this.ttl = ttl;
        }
    }

    public static class RateLimit {
        private long readsPerMinute = 100;
        private long writesPerMinute = 20;
        private long loginPerMinute = 10;
        private long registrationPerMinute = 5;

        public long getReadsPerMinute() {
            return readsPerMinute;
        }

        public void setReadsPerMinute(long readsPerMinute) {
            this.readsPerMinute = readsPerMinute;
        }

        public long getWritesPerMinute() {
            return writesPerMinute;
        }

        public void setWritesPerMinute(long writesPerMinute) {
            this.writesPerMinute = writesPerMinute;
        }

        public long getLoginPerMinute() {
            return loginPerMinute;
        }

        public void setLoginPerMinute(long loginPerMinute) {
            this.loginPerMinute = loginPerMinute;
        }

        public long getRegistrationPerMinute() {
            return registrationPerMinute;
        }

        public void setRegistrationPerMinute(long registrationPerMinute) {
            this.registrationPerMinute = registrationPerMinute;
        }
    }

    public static class Outbox {
        private boolean publisherEnabled = true;
        private Duration publishDelay = Duration.ofSeconds(5);
        private int batchSize = 50;

        public boolean isPublisherEnabled() {
            return publisherEnabled;
        }

        public void setPublisherEnabled(boolean publisherEnabled) {
            this.publisherEnabled = publisherEnabled;
        }

        public Duration getPublishDelay() {
            return publishDelay;
        }

        public void setPublishDelay(Duration publishDelay) {
            this.publishDelay = publishDelay;
        }

        public int getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
    }

    public static class Messaging {
        private boolean enabled = true;
        private String topic = "reward.events";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }
    }
}
