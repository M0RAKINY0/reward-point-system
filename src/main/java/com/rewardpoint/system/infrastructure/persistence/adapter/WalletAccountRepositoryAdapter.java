package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.WalletAccountRepositoryPort;
import com.rewardpoint.system.domain.wallet.WalletAccount;
import com.rewardpoint.system.infrastructure.persistence.entity.WalletAccountEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.WalletAccountJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class WalletAccountRepositoryAdapter implements WalletAccountRepositoryPort {

    private final WalletAccountJpaRepository repository;

    public WalletAccountRepositoryAdapter(WalletAccountJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public WalletAccount save(WalletAccount account) {
        WalletAccountEntity entity = repository.findById(account.userId())
                .orElseGet(() -> new WalletAccountEntity(account.userId(), account.currency(), account.balanceKobo()));
        entity.setBalanceKobo(account.balanceKobo());
        WalletAccountEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<WalletAccount> findByUserId(UUID userId) {
        return repository.findById(userId).map(this::toDomain);
    }

    @Override
    public Optional<WalletAccount> findForUpdate(UUID userId) {
        return repository.findForUpdate(userId).map(this::toDomain);
    }

    private WalletAccount toDomain(WalletAccountEntity entity) {
        return new WalletAccount(entity.getUserId(), entity.getCurrency(), entity.getBalanceKobo());
    }
}
