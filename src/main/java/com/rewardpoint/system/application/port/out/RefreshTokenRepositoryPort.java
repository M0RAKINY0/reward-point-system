package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.auth.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepositoryPort {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findForUpdateByHash(String tokenHash);
}
