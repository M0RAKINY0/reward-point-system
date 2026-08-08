package com.rewardpoint.system.application.exception;

public class InvalidCredentialsException extends RewardApplicationException {

    public InvalidCredentialsException() {
        super("AUTHENTICATION_FAILED", "Email or password is invalid", 401);
    }
}
