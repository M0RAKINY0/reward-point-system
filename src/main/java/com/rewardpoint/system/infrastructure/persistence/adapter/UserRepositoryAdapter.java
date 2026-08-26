package com.rewardpoint.system.infrastructure.persistence.adapter;

import com.rewardpoint.system.application.port.out.UserRepositoryPort;
import com.rewardpoint.system.domain.user.User;
import com.rewardpoint.system.infrastructure.persistence.entity.UserEntity;
import com.rewardpoint.system.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository repository;

    public UserRepositoryAdapter(UserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        UserEntity saved = repository.save(new UserEntity(user.id(), user.displayName(), user.status(), user.createdAt()));
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return repository.findById(userId).map(this::toDomain);
    }

    private User toDomain(UserEntity entity) {
        return new User(entity.getId(), entity.getDisplayName(), entity.getStatus(), entity.getCreatedAt());
    }
}
