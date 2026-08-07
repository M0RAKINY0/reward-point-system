package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.RedemptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RedemptionJpaRepository extends JpaRepository<RedemptionEntity, UUID> {

    Optional<RedemptionEntity> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
