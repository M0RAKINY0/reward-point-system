package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.WalletLedgerRepositoryPort;
import com.rewardpoint.system.domain.wallet.WalletTransaction;
import com.rewardpoint.system.infrastructure.persistence.entity.WalletLedgerEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.WalletLedgerJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class WalletLedgerRepositoryAdapter implements WalletLedgerRepositoryPort {

    private final WalletLedgerJpaRepository repository;

    public WalletLedgerRepositoryAdapter(WalletLedgerJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public WalletTransaction save(WalletTransaction transaction) {
        return toDomain(repository.save(new WalletLedgerEntity(
                transaction.id(), transaction.userId(), transaction.type(), transaction.amountKobo(),
                transaction.currency(), transaction.balanceAfterKobo(), transaction.referenceType(),
                transaction.referenceId(), transaction.description(), transaction.createdAt())));
    }

    @Override
    public Page<WalletTransaction> findByUserId(UUID userId, Pageable pageable) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDomain);
    }

    private WalletTransaction toDomain(WalletLedgerEntity entity) {
        return new WalletTransaction(entity.getId(), entity.getUserId(), entity.getType(), entity.getAmountKobo(),
                entity.getCurrency(), entity.getBalanceAfterKobo(), entity.getReferenceType(), entity.getReferenceId(),
                entity.getDescription(), entity.getCreatedAt());
    }
}
