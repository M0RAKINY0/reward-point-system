package com.rewardpoint.system.application.exception;

public class ConflictException extends RewardApplicationException {

    public ConflictException(String code, String message) {
        super(code, message, 409);
    }
}
