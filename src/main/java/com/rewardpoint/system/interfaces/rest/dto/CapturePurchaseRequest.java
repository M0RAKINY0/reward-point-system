package com.rewardpoint.system.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CapturePurchaseRequest(
        @NotBlank(message = "purchaseId is required")
        @Size(max = 100, message = "purchaseId must not exceed 100 characters")
        String purchaseId,
        @NotNull(message = "amountKobo is required")
        @Positive(message = "amountKobo must be greater than zero")
        Long amountKobo,
        @NotBlank(message = "currency is required")
        @Size(min = 3, max = 3, message = "currency must be a three-letter code")
        String currency) {
}
