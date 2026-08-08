package com.rewardpoint.system.application.exception;

public class InvalidRefreshTokenException extends RewardApplicationException {

    public InvalidRefreshTokenException() {
        super("INVALID_REFRESH_TOKEN", "The refresh session is no longer valid", 401);
    }
}
