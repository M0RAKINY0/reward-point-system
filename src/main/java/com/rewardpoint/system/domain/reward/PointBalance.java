package com.rewardpoint.system.domain.reward;

import java.util.UUID;

public record PointBalance(UUID userId, long availablePoints) {
}
