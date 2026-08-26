package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.reward.PointAccount;

import java.util.Optional;
import java.util.UUID;

public interface PointAccountRepositoryPort {

    PointAccount save(PointAccount account);

    Optional<PointAccount> findByUserId(UUID userId);

    Optional<PointAccount> findForUpdate(UUID userId);
}
