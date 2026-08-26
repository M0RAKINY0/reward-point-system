package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.AuthSessionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthSessionJpaRepository extends JpaRepository<AuthSessionEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthSessionEntity s where s.id = :id")
    Optional<AuthSessionEntity> findForUpdate(@Param("id") UUID id);

    List<AuthSessionEntity> findByUserIdAndRevokedAtIsNull(UUID userId);
}
