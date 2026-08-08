package com.rewardpoint.system.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "displayName is required")
        @Size(max = 100, message = "displayName must not exceed 100 characters")
        String displayName,
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        @Size(max = 320, message = "email must not exceed 320 characters")
        String email,
        @NotBlank(message = "password is required")
        @Size(min = 12, max = 128, message = "password must be between 12 and 128 characters")
        String password) {
}
