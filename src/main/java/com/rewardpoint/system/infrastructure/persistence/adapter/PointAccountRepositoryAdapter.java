package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.PointAccountRepositoryPort;
import com.rewardpoint.system.domain.reward.PointAccount;
import com.rewardpoint.system.infrastructure.persistence.entity.PointAccountEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.PointAccountJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PointAccountRepositoryAdapter implements PointAccountRepositoryPort {

    private final PointAccountJpaRepository repository;

    public PointAccountRepositoryAdapter(PointAccountJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public PointAccount save(PointAccount account) {
        PointAccountEntity entity = repository.findById(account.userId())
                .orElseGet(() -> new PointAccountEntity(account.userId(), account.availablePoints()));
        entity.setAvailablePoints(account.availablePoints());
        PointAccountEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PointAccount> findByUserId(UUID userId) {
        return repository.findById(userId).map(this::toDomain);
    }

    @Override
    public Optional<PointAccount> findForUpdate(UUID userId) {
        return repository.findForUpdate(userId).map(this::toDomain);
    }

    private PointAccount toDomain(PointAccountEntity entity) {
        return new PointAccount(entity.getUserId(), entity.getAvailablePoints());
    }
}
