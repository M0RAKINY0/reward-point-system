package com.rewardpoint.system.infrastructure.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rewardpoint.system.application.port.out.BalanceCachePort;
import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.domain.reward.PointBalance;
import com.rewardpoint.system.domain.wallet.WalletBalance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class RedisBalanceCacheAdapter implements BalanceCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisBalanceCacheAdapter.class);
    private static final String POINTS_PREFIX = "reward:balance:points:";
    private static final String WALLET_PREFIX = "reward:balance:wallet:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final RewardProperties properties;

    public RedisBalanceCacheAdapter(StringRedisTemplate redis, ObjectMapper objectMapper, RewardProperties properties) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public Optional<PointBalance> getPoints(UUID userId) {
        return read(POINTS_PREFIX + userId, PointBalance.class);
    }

    @Override
    public Optional<WalletBalance> getWallet(UUID userId) {
        return read(WALLET_PREFIX + userId, WalletBalance.class);
    }

    @Override
    public void putPoints(PointBalance balance) {
        write(POINTS_PREFIX + balance.userId(), balance);
    }

    @Override
    public void putWallet(WalletBalance balance) {
        write(WALLET_PREFIX + balance.userId(), balance);
    }

    @Override
    public void evict(UUID userId) {
        try {
            redis.delete(POINTS_PREFIX + userId);
            redis.delete(WALLET_PREFIX + userId);
        } catch (RuntimeException exception) {
            log.warn("Balance cache eviction failed for userId={}", userId, exception);
        }
    }

    private <T> Optional<T> read(String key, Class<T> type) {
        try {
            String value = redis.opsForValue().get(key);
            if (value == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(value, type));
        } catch (JsonProcessingException | RuntimeException exception) {
            log.debug("Balance cache read failed for key={}", key, exception);
            return Optional.empty();
        }
    }

    private void write(String key, Object value) {
        try {
            redis.opsForValue().set(
                    key,
                    objectMapper.writeValueAsString(value),
                    properties.getCache().getTtl().toMillis(),
                    TimeUnit.MILLISECONDS);
        } catch (JsonProcessingException | RuntimeException exception) {
            log.debug("Balance cache write failed for key={}", key, exception);
        }
    }
}
