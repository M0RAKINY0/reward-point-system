package com.rewardpoint.system.application;

import com.rewardpoint.system.application.command.CapturePurchaseCommand;
import com.rewardpoint.system.application.command.RedeemPointsCommand;
import com.rewardpoint.system.application.port.out.BalanceCachePort;
import com.rewardpoint.system.application.port.out.EventPayloadPort;
import com.rewardpoint.system.application.port.out.OutboxEventRepositoryPort;
import com.rewardpoint.system.application.port.out.PointAccountRepositoryPort;
import com.rewardpoint.system.application.port.out.PointLedgerRepositoryPort;
import com.rewardpoint.system.application.port.out.PurchaseRewardRepositoryPort;
import com.rewardpoint.system.application.port.out.RedemptionRepositoryPort;
import com.rewardpoint.system.application.port.out.UserRepositoryPort;
import com.rewardpoint.system.application.port.out.WalletAccountRepositoryPort;
import com.rewardpoint.system.application.port.out.WalletLedgerRepositoryPort;
import com.rewardpoint.system.application.service.RewardApplicationService;
import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.domain.common.Currency;
import com.rewardpoint.system.domain.reward.PointAccount;
import com.rewardpoint.system.domain.reward.PurchaseReward;
import com.rewardpoint.system.domain.reward.PurchaseRewardPolicy;
import com.rewardpoint.system.domain.user.User;
import com.rewardpoint.system.domain.wallet.Redemption;
import com.rewardpoint.system.domain.wallet.WalletAccount;
import com.rewardpoint.system.infrastructure.observability.RewardMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RewardApplicationServiceTest {

    @Mock UserRepositoryPort userRepository;
    @Mock PointAccountRepositoryPort pointAccountRepository;
    @Mock WalletAccountRepositoryPort walletAccountRepository;
    @Mock PurchaseRewardRepositoryPort purchaseRewardRepository;
    @Mock RedemptionRepositoryPort redemptionRepository;
    @Mock PointLedgerRepositoryPort pointLedgerRepository;
    @Mock WalletLedgerRepositoryPort walletLedgerRepository;
    @Mock OutboxEventRepositoryPort outboxEventRepository;
    @Mock BalanceCachePort balanceCache;
    @Mock EventPayloadPort eventPayload;
    @Mock RewardMetrics metrics;

    private RewardApplicationService service;
    private final UUID userId = UUID.randomUUID();
    private final User user = new User(userId, "Test User", "ACTIVE", Instant.parse("2026-01-01T00:00:00Z"));

    @BeforeEach
    void setUp() {
        RewardProperties properties = new RewardProperties();
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new RewardApplicationService(userRepository, pointAccountRepository, walletAccountRepository,
                purchaseRewardRepository, redemptionRepository, pointLedgerRepository, walletLedgerRepository,
                outboxEventRepository, balanceCache, eventPayload, new PurchaseRewardPolicy(10_000), properties,
                clock, metrics);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    }

    @Test
    void awardsPointsAndWritesLedgerAndOutbox() {
        when(eventPayload.serialize(any())).thenReturn("{}");
        when(purchaseRewardRepository.findByUserIdAndPurchaseId(userId, "purchase-1"))
                .thenReturn(Optional.empty());
        when(pointAccountRepository.findForUpdate(userId)).thenReturn(Optional.of(new PointAccount(userId, 0)));

        var result = service.capturePurchase(userId, new CapturePurchaseCommand("purchase-1", 1_000_000, "NGN"));

        assertThat(result.reward().pointsAwarded()).isEqualTo(100);
        assertThat(result.reward().pointsBalanceAfter()).isEqualTo(100);
        verify(pointLedgerRepository).save(any());
        verify(outboxEventRepository).save(any());
        verify(balanceCache).evict(userId);
    }

    @Test
    void rejectsConflictingPurchaseReplay() {
        PurchaseReward existing = new PurchaseReward(UUID.randomUUID(), userId, "purchase-1", 1_000_000,
                Currency.NGN, 100, 100, Instant.now());
        when(purchaseRewardRepository.findByUserIdAndPurchaseId(userId, "purchase-1"))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.capturePurchase(userId,
                new CapturePurchaseCommand("purchase-1", 2_000_000, "NGN")))
                .hasMessageContaining("different purchase details");
    }

    @Test
    void atomicallyRedeemsPointsIntoWallet() {
        when(eventPayload.serialize(any())).thenReturn("{}");
        when(redemptionRepository.findByUserIdAndIdempotencyKey(userId, "redeem-1"))
                .thenReturn(Optional.empty());
        when(pointAccountRepository.findForUpdate(userId)).thenReturn(Optional.of(new PointAccount(userId, 100)));
        when(walletAccountRepository.findForUpdate(userId)).thenReturn(Optional.of(new WalletAccount(userId, Currency.NGN, 0)));

        var result = service.redeemPoints(userId, new RedeemPointsCommand("redeem-1", 100));

        assertThat(result.redemption().amountKobo()).isEqualTo(100);
        assertThat(result.redemption().pointBalanceAfter()).isZero();
        assertThat(result.redemption().walletBalanceAfterKobo()).isEqualTo(100);
        verify(pointLedgerRepository).save(any());
        verify(walletLedgerRepository).save(any());
        verify(outboxEventRepository, org.mockito.Mockito.times(2)).save(any());
    }
}
