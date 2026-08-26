package com.rewardpoint.system.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("authorizationService")
public class AuthorizationService {

    public boolean isOwner(UUID userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            return false;
        }
        try {
            return userId.equals(UUID.fromString(authentication.getName()));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
