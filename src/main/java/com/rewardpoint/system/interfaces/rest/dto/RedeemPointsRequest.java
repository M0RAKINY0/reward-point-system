package com.rewardpoint.system.interfaces.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RedeemPointsRequest(
        @NotNull(message = "points is required")
        @Min(value = 100, message = "at least 100 points are required")
        Long points) {
}
