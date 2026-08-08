package com.rewardpoint.system.infrastructure.persistence.repository;

import com.rewardpoint.system.infrastructure.persistence.entity.UserCredentialEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserCredentialJpaRepository extends JpaRepository<UserCredentialEntity, UUID> {

    Optional<UserCredentialEntity> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from UserCredentialEntity c where c.email = :email")
    Optional<UserCredentialEntity> findForUpdateByEmail(@Param("email") String email);
}
