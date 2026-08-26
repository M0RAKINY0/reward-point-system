package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.wallet.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface WalletLedgerRepositoryPort {

    WalletTransaction save(WalletTransaction transaction);

    Page<WalletTransaction> findByUserId(UUID userId, Pageable pageable);
}
