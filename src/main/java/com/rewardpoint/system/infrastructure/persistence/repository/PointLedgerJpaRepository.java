package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.PointLedgerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PointLedgerJpaRepository extends JpaRepository<PointLedgerEntity, UUID> {

    Page<PointLedgerEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
