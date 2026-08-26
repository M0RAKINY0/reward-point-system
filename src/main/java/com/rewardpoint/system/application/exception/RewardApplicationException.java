package com.rewardpoint.system.application.exception;

public class RewardApplicationException extends RuntimeException {

    private final String code;
    private final int httpStatus;

    public RewardApplicationException(String code, String message, int httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
