package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.wallet.Redemption;

import java.util.Optional;
import java.util.UUID;

public interface RedemptionRepositoryPort {

    Redemption save(Redemption redemption);

    Optional<Redemption> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
