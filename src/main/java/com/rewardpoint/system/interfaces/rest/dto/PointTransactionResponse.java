package com.rewardpoint.system.interfaces.rest.dto;

import com.rewardpoint.system.domain.reward.PointTransaction;

import java.time.Instant;
import java.util.UUID;

public record PointTransactionResponse(
        UUID id,
        String type,
        long pointsDelta,
        long balanceAfter,
        String referenceType,
        String referenceId,
        String description,
        Instant createdAt) {

    public static PointTransactionResponse from(PointTransaction transaction) {
        return new PointTransactionResponse(transaction.id(), transaction.type(), transaction.pointsDelta(),
                transaction.balanceAfter(), transaction.referenceType(), transaction.referenceId(),
                transaction.description(), transaction.createdAt());
    }
}
