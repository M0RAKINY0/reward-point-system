package com.rewardpoint.system.application.service;

import com.rewardpoint.system.application.exception.ResourceNotFoundException;
import com.rewardpoint.system.application.port.out.PointAccountRepositoryPort;
import com.rewardpoint.system.application.port.out.UserRepositoryPort;
import com.rewardpoint.system.application.port.out.WalletAccountRepositoryPort;
import com.rewardpoint.system.domain.common.Currency;
import com.rewardpoint.system.domain.reward.PointAccount;
import com.rewardpoint.system.domain.user.User;
import com.rewardpoint.system.domain.wallet.WalletAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class UserApplicationService {

    private final UserRepositoryPort userRepository;
    private final PointAccountRepositoryPort pointAccountRepository;
    private final WalletAccountRepositoryPort walletAccountRepository;
    private final Clock clock;

    public UserApplicationService(
            UserRepositoryPort userRepository,
            PointAccountRepositoryPort pointAccountRepository,
            WalletAccountRepositoryPort walletAccountRepository,
            Clock clock) {
        this.userRepository = userRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.walletAccountRepository = walletAccountRepository;
        this.clock = clock;
    }

    @Transactional
    public User createUser(String displayName) {
        User user = User.create(displayName.trim(), clock);
        userRepository.save(user);
        pointAccountRepository.save(new PointAccount(user.id(), 0));
        walletAccountRepository.save(new WalletAccount(user.id(), Currency.NGN, 0));
        return user;
    }

    @Transactional(readOnly = true)
    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
