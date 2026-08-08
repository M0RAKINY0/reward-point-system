package com.rewardpoint.system.application.port.out;

import com.rewardpoint.system.domain.auth.UserCredential;

import java.util.Optional;

public interface UserCredentialRepositoryPort {

    Optional<UserCredential> findByEmail(String email);

    Optional<UserCredential> findForUpdateByEmail(String email);

    UserCredential save(UserCredential credential);
}
