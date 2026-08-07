package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.PurchaseRewardRepositoryPort;
import com.rewardpoint.system.domain.reward.PurchaseReward;
import com.rewardpoint.system.infrastructure.persistence.entity.PurchaseRewardEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.PurchaseRewardJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PurchaseRewardRepositoryAdapter implements PurchaseRewardRepositoryPort {

    private final PurchaseRewardJpaRepository repository;

    public PurchaseRewardRepositoryAdapter(PurchaseRewardJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public PurchaseReward save(PurchaseReward reward) {
        return toDomain(repository.save(new PurchaseRewardEntity(
                reward.id(), reward.userId(), reward.purchaseId(), reward.amountKobo(), reward.currency(),
                reward.pointsAwarded(), reward.pointsBalanceAfter(), reward.createdAt())));
    }

    @Override
    public Optional<PurchaseReward> findByUserIdAndPurchaseId(UUID userId, String purchaseId) {
        return repository.findByUserIdAndPurchaseId(userId, purchaseId).map(this::toDomain);
    }

    private PurchaseReward toDomain(PurchaseRewardEntity entity) {
        return new PurchaseReward(entity.getId(), entity.getUserId(), entity.getPurchaseId(), entity.getAmountKobo(),
                entity.getCurrency(), entity.getPointsAwarded(), entity.getPointsBalanceAfter(), entity.getCreatedAt());
    }
}
