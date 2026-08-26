package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.RefreshTokenRepositoryPort;
import com.rewardpoint.system.domain.auth.RefreshToken;
import com.rewardpoint.system.infrastructure.persistence.entity.RefreshTokenEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository repository;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        RefreshTokenEntity saved = repository.save(new RefreshTokenEntity(
                token.id(), token.sessionId(), token.userId(), token.tokenHash(),
                token.createdAt(), token.expiresAt(), token.usedAt(), token.revokedAt(),
                token.revokeReason(), token.replacedById()));
        return toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findForUpdateByHash(String tokenHash) {
        return repository.findForUpdateByHash(tokenHash).map(this::toDomain);
    }

    private RefreshToken toDomain(RefreshTokenEntity entity) {
        return new RefreshToken(
                entity.getId(), entity.getSessionId(), entity.getUserId(), entity.getTokenHash(),
                entity.getCreatedAt(), entity.getExpiresAt(), entity.getUsedAt(), entity.getRevokedAt(),
                entity.getRevokeReason(), entity.getReplacedById());
    }
}
