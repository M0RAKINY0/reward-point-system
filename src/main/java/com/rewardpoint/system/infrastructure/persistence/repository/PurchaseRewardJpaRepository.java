package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.PurchaseRewardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PurchaseRewardJpaRepository extends JpaRepository<PurchaseRewardEntity, UUID> {

    Optional<PurchaseRewardEntity> findByUserIdAndPurchaseId(UUID userId, String purchaseId);
}
