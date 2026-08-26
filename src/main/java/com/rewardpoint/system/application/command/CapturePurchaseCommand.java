package com.rewardpoint.system.application.command;

public record CapturePurchaseCommand(String purchaseId, long amountKobo, String currency) {
}
