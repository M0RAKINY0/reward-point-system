package com.rewardpoint.system.application.exception;

public class InsufficientPointsException extends RewardApplicationException {

    public InsufficientPointsException(long requested, long available) {
        super("INSUFFICIENT_POINTS", "Requested " + requested + " points but only " + available + " are available", 422);
    }
}
