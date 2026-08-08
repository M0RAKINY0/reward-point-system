package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.auth.AuthSession;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepositoryPort {

    AuthSession save(AuthSession session);

    Optional<AuthSession> findById(UUID sessionId);

    Optional<AuthSession> findForUpdate(UUID sessionId);

    void revoke(UUID sessionId, String reason, Instant now);

    void revokeAllForUser(UUID userId, String reason, Instant now);

    boolean isActive(UUID sessionId, Instant now);
}
