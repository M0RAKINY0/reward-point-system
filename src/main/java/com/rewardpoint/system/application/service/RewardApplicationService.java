package com.rewardpoint.system.application.service;

import com.rewardpoint.system.application.command.CapturePurchaseCommand;
import com.rewardpoint.system.application.command.RedeemPointsCommand;
import com.rewardpoint.system.application.exception.BadRequestException;
import com.rewardpoint.system.application.exception.ConflictException;
import com.rewardpoint.system.application.exception.InsufficientPointsException;
import com.rewardpoint.system.application.exception.ResourceNotFoundException;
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
import com.rewardpoint.system.application.result.PurchaseRewardResult;
import com.rewardpoint.system.application.result.RedemptionResult;
import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.domain.common.Currency;
import com.rewardpoint.system.domain.outbox.OutboxEvent;
import com.rewardpoint.system.domain.reward.PointAccount;
import com.rewardpoint.system.domain.reward.PointTransaction;
import com.rewardpoint.system.domain.reward.PurchaseReward;
import com.rewardpoint.system.domain.reward.RewardCalculation;
import com.rewardpoint.system.domain.reward.RewardPolicy;
import com.rewardpoint.system.domain.wallet.Redemption;
import com.rewardpoint.system.domain.wallet.WalletAccount;
import com.rewardpoint.system.domain.wallet.WalletTransaction;
import com.rewardpoint.system.infrastructure.observability.RewardMetrics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class RewardApplicationService {

    private final UserRepositoryPort userRepository;
    private final PointAccountRepositoryPort pointAccountRepository;
    private final WalletAccountRepositoryPort walletAccountRepository;
    private final PurchaseRewardRepositoryPort purchaseRewardRepository;
    private final RedemptionRepositoryPort redemptionRepository;
    private final PointLedgerRepositoryPort pointLedgerRepository;
    private final WalletLedgerRepositoryPort walletLedgerRepository;
    private final OutboxEventRepositoryPort outboxEventRepository;
    private final BalanceCachePort balanceCache;
    private final EventPayloadPort eventPayload;
    private final RewardPolicy rewardPolicy;
    private final RewardProperties properties;
    private final Clock clock;
    private final RewardMetrics metrics;

    public RewardApplicationService(
            UserRepositoryPort userRepository,
            PointAccountRepositoryPort pointAccountRepository,
            WalletAccountRepositoryPort walletAccountRepository,
            PurchaseRewardRepositoryPort purchaseRewardRepository,
            RedemptionRepositoryPort redemptionRepository,
            PointLedgerRepositoryPort pointLedgerRepository,
            WalletLedgerRepositoryPort walletLedgerRepository,
            OutboxEventRepositoryPort outboxEventRepository,
            BalanceCachePort balanceCache,
            EventPayloadPort eventPayload,
            RewardPolicy rewardPolicy,
            RewardProperties properties,
            Clock clock,
            RewardMetrics metrics) {
        this.userRepository = userRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.walletAccountRepository = walletAccountRepository;
        this.purchaseRewardRepository = purchaseRewardRepository;
        this.redemptionRepository = redemptionRepository;
        this.pointLedgerRepository = pointLedgerRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.balanceCache = balanceCache;
        this.eventPayload = eventPayload;
        this.rewardPolicy = rewardPolicy;
        this.properties = properties;
        this.clock = clock;
        this.metrics = metrics;
    }

    @Transactional
    public PurchaseRewardResult capturePurchase(UUID userId, CapturePurchaseCommand command) {
        requireUser(userId);
        String purchaseId = command.purchaseId().trim();
        Currency currency = parseCurrency(command.currency());

        var existing = purchaseRewardRepository.findByUserIdAndPurchaseId(userId, purchaseId);
        if (existing.isPresent()) {
            assertSamePurchase(existing.get(), command.amountKobo(), currency);
            metrics.idempotencyReplay();
            return new PurchaseRewardResult(existing.get(), true);
        }

        PointAccount current = pointAccountRepository.findForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Point account", userId));
        existing = purchaseRewardRepository.findByUserIdAndPurchaseId(userId, purchaseId);
        if (existing.isPresent()) {
            assertSamePurchase(existing.get(), command.amountKobo(), currency);
            metrics.idempotencyReplay();
            return new PurchaseRewardResult(existing.get(), true);
        }

        RewardCalculation calculation = rewardPolicy.calculate(command.amountKobo(), currency.name());
        PointAccount updated = current.credit(calculation.pointsAwarded());
        Instant now = Instant.now(clock);

        PurchaseReward reward = new PurchaseReward(
                UUID.randomUUID(), userId, purchaseId, command.amountKobo(), currency,
                calculation.pointsAwarded(), updated.availablePoints(), now);
        pointAccountRepository.save(updated);
        purchaseRewardRepository.save(reward);

        if (calculation.pointsAwarded() > 0) {
            pointLedgerRepository.save(new PointTransaction(
                    UUID.randomUUID(), userId, "EARN", calculation.pointsAwarded(),
                    updated.availablePoints(), "PURCHASE", purchaseId,
                    "Points earned from purchase", now));
        }

        outboxEventRepository.save(OutboxEvent.pending(
                "USER", userId, "PurchaseRewarded", 1,
                eventPayload.serialize(Map.of(
                        "eventId", UUID.randomUUID(),
                        "userId", userId,
                        "purchaseId", purchaseId,
                        "amountKobo", command.amountKobo(),
                        "currency", currency.name(),
                        "pointsAwarded", calculation.pointsAwarded(),
                        "pointsBalance", updated.availablePoints())), now));
        balanceCache.evict(userId);
        metrics.pointsEarned(calculation.pointsAwarded());
        return new PurchaseRewardResult(reward, false);
    }

    @Transactional
    public RedemptionResult redeemPoints(UUID userId, RedeemPointsCommand command) {
        requireUser(userId);
        String idempotencyKey = command.idempotencyKey().trim();
        if (idempotencyKey.isEmpty()) {
            throw new BadRequestException("INVALID_IDEMPOTENCY_KEY", "Idempotency-Key must not be blank");
        }
        if (command.points() < properties.getPolicy().getMinimumRedemptionPoints()) {
            throw new BadRequestException(
                    "MINIMUM_REDEMPTION_NOT_MET",
                    "At least " + properties.getPolicy().getMinimumRedemptionPoints() + " points are required");
        }

        var existing = redemptionRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            assertSameRedemption(existing.get(), command.points());
            metrics.idempotencyReplay();
            return new RedemptionResult(existing.get(), true);
        }

        PointAccount points = pointAccountRepository.findForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Point account", userId));
        existing = redemptionRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            assertSameRedemption(existing.get(), command.points());
            metrics.idempotencyReplay();
            return new RedemptionResult(existing.get(), true);
        }
        if (command.points() > points.availablePoints()) {
            throw new InsufficientPointsException(command.points(), points.availablePoints());
        }

        WalletAccount wallet = walletAccountRepository.findForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", userId));
        long amountKobo;
        try {
            amountKobo = Math.multiplyExact(command.points(), properties.getPolicy().getRedemptionKoboPerPoint());
        } catch (ArithmeticException exception) {
            throw new BadRequestException("AMOUNT_TOO_LARGE", "Redemption amount is too large");
        }

        PointAccount updatedPoints = points.debit(command.points());
        WalletAccount updatedWallet = wallet.credit(amountKobo);
        Instant now = Instant.now(clock);
        Redemption redemption = new Redemption(
                UUID.randomUUID(), userId, idempotencyKey, command.points(), amountKobo,
                Currency.NGN, "COMPLETED", updatedPoints.availablePoints(),
                updatedWallet.balanceKobo(), now);

        pointAccountRepository.save(updatedPoints);
        walletAccountRepository.save(updatedWallet);
        redemptionRepository.save(redemption);
        pointLedgerRepository.save(new PointTransaction(
                UUID.randomUUID(), userId, "REDEEM", -command.points(), updatedPoints.availablePoints(),
                "REDEMPTION", redemption.id().toString(), "Points redeemed to wallet", now));
        walletLedgerRepository.save(new WalletTransaction(
                UUID.randomUUID(), userId, "CREDIT", amountKobo, Currency.NGN,
                updatedWallet.balanceKobo(), "REDEMPTION", redemption.id().toString(),
                "Wallet credited from points redemption", now));

        outboxEventRepository.save(OutboxEvent.pending(
                "REDEMPTION", redemption.id(), "PointsRedeemed", 1,
                eventPayload.serialize(Map.of(
                        "eventId", UUID.randomUUID(),
                        "redemptionId", redemption.id(),
                        "userId", userId,
                        "points", command.points(),
                        "pointsBalance", updatedPoints.availablePoints())), now));
        outboxEventRepository.save(OutboxEvent.pending(
                "REDEMPTION", redemption.id(), "WalletCredited", 1,
                eventPayload.serialize(Map.of(
                        "eventId", UUID.randomUUID(),
                        "redemptionId", redemption.id(),
                        "userId", userId,
                        "amountKobo", amountKobo,
                        "currency", Currency.NGN.name(),
                        "walletBalanceKobo", updatedWallet.balanceKobo())), now));
        balanceCache.evict(userId);
        metrics.pointsRedeemed(command.points());
        metrics.walletCredited(amountKobo);
        return new RedemptionResult(redemption, false);
    }

    private void requireUser(UUID userId) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new ResourceNotFoundException("User", userId);
        }
    }

    private Currency parseCurrency(String value) {
        if (value == null) {
            throw new BadRequestException("INVALID_CURRENCY", "Currency is required");
        }
        try {
            return Currency.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("UNSUPPORTED_CURRENCY", "Only NGN is supported");
        }
    }

    private void assertSamePurchase(PurchaseReward existing, long amountKobo, Currency currency) {
        if (existing.amountKobo() != amountKobo || existing.currency() != currency) {
            throw new ConflictException(
                    "PURCHASE_ID_REUSED",
                    "purchaseId has already been used with different purchase details");
        }
    }

    private void assertSameRedemption(Redemption existing, long points) {
        if (existing.points() != points) {
            throw new ConflictException(
                    "IDEMPOTENCY_KEY_REUSED",
                    "Idempotency-Key has already been used with a different point amount");
        }
    }
}
