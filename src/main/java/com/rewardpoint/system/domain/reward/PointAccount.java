package com.rewardpoint.system.domain.reward;

import java.util.UUID;

public record PointAccount(UUID userId, long availablePoints) {

    public PointAccount credit(long points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points to credit cannot be negative");
        }
        return new PointAccount(userId, Math.addExact(availablePoints, points));
    }

    public PointAccount debit(long points) {
        if (points < 0 || points > availablePoints) {
            throw new IllegalArgumentException("Insufficient points");
        }
        return new PointAccount(userId, availablePoints - points);
    }
}
