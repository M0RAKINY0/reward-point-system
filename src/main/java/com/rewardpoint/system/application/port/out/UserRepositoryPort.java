package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.user.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID userId);
}
