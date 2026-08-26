package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.PointLedgerRepositoryPort;
import com.rewardpoint.system.domain.reward.PointTransaction;
import com.rewardpoint.system.infrastructure.persistence.entity.PointLedgerEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.PointLedgerJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PointLedgerRepositoryAdapter implements PointLedgerRepositoryPort {

    private final PointLedgerJpaRepository repository;

    public PointLedgerRepositoryAdapter(PointLedgerJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public PointTransaction save(PointTransaction transaction) {
        return toDomain(repository.save(new PointLedgerEntity(
                transaction.id(), transaction.userId(), transaction.type(), transaction.pointsDelta(),
                transaction.balanceAfter(), transaction.referenceType(), transaction.referenceId(),
                transaction.description(), transaction.createdAt())));
    }

    @Override
    public Page<PointTransaction> findByUserId(UUID userId, Pageable pageable) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDomain);
    }

    private PointTransaction toDomain(PointLedgerEntity entity) {
        return new PointTransaction(entity.getId(), entity.getUserId(), entity.getType(), entity.getPointsDelta(),
                entity.getBalanceAfter(), entity.getReferenceType(), entity.getReferenceId(), entity.getDescription(),
                entity.getCreatedAt());
    }
}
