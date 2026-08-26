package com.rewardpoint.system.interfaces.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        @Size(max = 320, message = "email must not exceed 320 characters")
        String email,
        @NotBlank(message = "password is required")
        @Size(max = 128, message = "password must not exceed 128 characters")
        String password) {
}
