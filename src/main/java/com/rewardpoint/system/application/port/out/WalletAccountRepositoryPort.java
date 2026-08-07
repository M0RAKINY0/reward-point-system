package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.wallet.WalletAccount;

import java.util.Optional;
import java.util.UUID;

public interface WalletAccountRepositoryPort {

    WalletAccount save(WalletAccount account);

    Optional<WalletAccount> findByUserId(UUID userId);

    Optional<WalletAccount> findForUpdate(UUID userId);
}
