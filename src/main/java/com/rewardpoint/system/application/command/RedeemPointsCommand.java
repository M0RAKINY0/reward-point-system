package com.rewardpoint.system.application.command;

public record RedeemPointsCommand(String idempotencyKey, long points) {
}
