package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.reward.PointTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PointLedgerRepositoryPort {

    PointTransaction save(PointTransaction transaction);

    Page<PointTransaction> findByUserId(UUID userId, Pageable pageable);
}
