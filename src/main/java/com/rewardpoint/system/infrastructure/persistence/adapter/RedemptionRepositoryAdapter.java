package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.RedemptionRepositoryPort;
import com.rewardpoint.system.domain.wallet.Redemption;
import com.rewardpoint.system.infrastructure.persistence.entity.RedemptionEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.RedemptionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class RedemptionRepositoryAdapter implements RedemptionRepositoryPort {

    private final RedemptionJpaRepository repository;

    public RedemptionRepositoryAdapter(RedemptionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Redemption save(Redemption redemption) {
        return toDomain(repository.save(new RedemptionEntity(
                redemption.id(), redemption.userId(), redemption.idempotencyKey(), redemption.points(),
                redemption.amountKobo(), redemption.currency(), redemption.status(),
                redemption.pointBalanceAfter(), redemption.walletBalanceAfterKobo(), redemption.createdAt())));
    }

    @Override
    public Optional<Redemption> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey) {
        return repository.findByUserIdAndIdempotencyKey(userId, idempotencyKey).map(this::toDomain);
    }

    private Redemption toDomain(RedemptionEntity entity) {
        return new Redemption(entity.getId(), entity.getUserId(), entity.getIdempotencyKey(), entity.getPoints(),
                entity.getAmountKobo(), entity.getCurrency(), entity.getStatus(), entity.getPointBalanceAfter(),
                entity.getWalletBalanceAfterKobo(), entity.getCreatedAt());
    }
}
