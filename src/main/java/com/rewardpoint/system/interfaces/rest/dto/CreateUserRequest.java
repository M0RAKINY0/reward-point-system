package com.rewardpoint.system.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "displayName is required")
        @Size(max = 100, message = "displayName must not exceed 100 characters")
        String displayName) {
}
