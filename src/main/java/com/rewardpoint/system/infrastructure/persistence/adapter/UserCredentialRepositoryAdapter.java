package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.UserCredentialRepositoryPort;
import com.rewardpoint.system.domain.auth.UserCredential;
import com.rewardpoint.system.infrastructure.persistence.entity.UserCredentialEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.UserCredentialJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserCredentialRepositoryAdapter implements UserCredentialRepositoryPort {

    private final UserCredentialJpaRepository repository;

    public UserCredentialRepositoryAdapter(UserCredentialJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserCredential> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<UserCredential> findForUpdateByEmail(String email) {
        return repository.findForUpdateByEmail(email).map(this::toDomain);
    }

    @Override
    public UserCredential save(UserCredential credential) {
        UserCredentialEntity saved = repository.save(new UserCredentialEntity(
                credential.userId(), credential.email(), credential.passwordHash(),
                credential.failedLoginAttempts(), credential.lockedUntil(),
                credential.createdAt(), credential.updatedAt()));
        return toDomain(saved);
    }

    private UserCredential toDomain(UserCredentialEntity entity) {
        return new UserCredential(
                entity.getUserId(), entity.getEmail(), entity.getPasswordHash(),
                entity.getFailedLoginAttempts(), entity.getLockedUntil(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
