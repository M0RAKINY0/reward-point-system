package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.AuthSessionRepositoryPort;
import com.rewardpoint.system.domain.auth.AuthSession;
import com.rewardpoint.system.infrastructure.persistence.entity.AuthSessionEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.AuthSessionJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class AuthSessionRepositoryAdapter implements AuthSessionRepositoryPort {

    private final AuthSessionJpaRepository repository;

    public AuthSessionRepositoryAdapter(AuthSessionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public AuthSession save(AuthSession session) {
        AuthSessionEntity saved = repository.save(new AuthSessionEntity(
                session.id(), session.userId(), session.createdAt(), session.expiresAt(),
                session.lastSeenAt(), session.revokedAt(), session.revokeReason(),
                session.userAgent(), session.ipAddress()));
        return toDomain(saved);
    }

    @Override
    public Optional<AuthSession> findById(UUID sessionId) {
        return repository.findById(sessionId).map(this::toDomain);
    }

    @Override
    public Optional<AuthSession> findForUpdate(UUID sessionId) {
        return repository.findForUpdate(sessionId).map(this::toDomain);
    }

    @Override
    public void revoke(UUID sessionId, String reason, Instant now) {
        repository.findById(sessionId)
                .map(this::toDomain)
                .map(session -> session.revoke(now, reason))
                .ifPresent(this::save);
    }

    @Override
    public void revokeAllForUser(UUID userId, String reason, Instant now) {
        repository.findByUserIdAndRevokedAtIsNull(userId).stream()
                .map(this::toDomain)
                .map(session -> session.revoke(now, reason))
                .forEach(this::save);
    }

    @Override
    public boolean isActive(UUID sessionId, Instant now) {
        return repository.findById(sessionId)
                .map(this::toDomain)
                .map(session -> session.isActive(now))
                .orElse(false);
    }

    private AuthSession toDomain(AuthSessionEntity entity) {
        return new AuthSession(
                entity.getId(), entity.getUserId(), entity.getCreatedAt(), entity.getExpiresAt(),
                entity.getLastSeenAt(), entity.getRevokedAt(), entity.getRevokeReason(),
                entity.getUserAgent(), entity.getIpAddress());
    }
}
