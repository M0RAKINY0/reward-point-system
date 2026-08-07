package com.rewardpoint.system.application.exception;

public class BadRequestException extends RewardApplicationException {

    public BadRequestException(String code, String message) {
        super(code, message, 400);
    }
}
