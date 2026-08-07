package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.WalletLedgerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WalletLedgerJpaRepository extends JpaRepository<WalletLedgerEntity, UUID> {

    Page<WalletLedgerEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
