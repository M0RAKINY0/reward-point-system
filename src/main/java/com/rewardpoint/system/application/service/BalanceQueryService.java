package com.rewardpoint.system.application.service;

import com.rewardpoint.system.application.exception.ResourceNotFoundException;
import com.rewardpoint.system.application.port.out.BalanceCachePort;
import com.rewardpoint.system.application.port.out.PointAccountRepositoryPort;
import com.rewardpoint.system.application.port.out.PointLedgerRepositoryPort;
import com.rewardpoint.system.application.port.out.UserRepositoryPort;
import com.rewardpoint.system.application.port.out.WalletAccountRepositoryPort;
import com.rewardpoint.system.application.port.out.WalletLedgerRepositoryPort;
import com.rewardpoint.system.domain.reward.PointBalance;
import com.rewardpoint.system.domain.reward.PointTransaction;
import com.rewardpoint.system.domain.wallet.WalletBalance;
import com.rewardpoint.system.domain.wallet.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BalanceQueryService {

    private final UserRepositoryPort userRepository;
    private final PointAccountRepositoryPort pointAccountRepository;
    private final WalletAccountRepositoryPort walletAccountRepository;
    private final PointLedgerRepositoryPort pointLedgerRepository;
    private final WalletLedgerRepositoryPort walletLedgerRepository;
    private final BalanceCachePort balanceCache;

    public BalanceQueryService(
            UserRepositoryPort userRepository,
            PointAccountRepositoryPort pointAccountRepository,
            WalletAccountRepositoryPort walletAccountRepository,
            PointLedgerRepositoryPort pointLedgerRepository,
            WalletLedgerRepositoryPort walletLedgerRepository,
            BalanceCachePort balanceCache) {
        this.userRepository = userRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.walletAccountRepository = walletAccountRepository;
        this.pointLedgerRepository = pointLedgerRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.balanceCache = balanceCache;
    }

    @Transactional(readOnly = true)
    public PointBalance getPoints(UUID userId) {
        requireUser(userId);
        return balanceCache.getPoints(userId).orElseGet(() -> {
            var account = pointAccountRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Point account", userId));
            var balance = new PointBalance(account.userId(), account.availablePoints());
            balanceCache.putPoints(balance);
            return balance;
        });
    }

    @Transactional(readOnly = true)
    public WalletBalance getWallet(UUID userId) {
        requireUser(userId);
        return balanceCache.getWallet(userId).orElseGet(() -> {
            var account = walletAccountRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet", userId));
            var balance = new WalletBalance(account.userId(), account.currency(), account.balanceKobo());
            balanceCache.putWallet(balance);
            return balance;
        });
    }

    @Transactional(readOnly = true)
    public Page<PointTransaction> getPointTransactions(UUID userId, Pageable pageable) {
        requireUser(userId);
        return pointLedgerRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<WalletTransaction> getWalletTransactions(UUID userId, Pageable pageable) {
        requireUser(userId);
        return walletLedgerRepository.findByUserId(userId, pageable);
    }

    private void requireUser(UUID userId) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new ResourceNotFoundException("User", userId);
        }
    }
}
