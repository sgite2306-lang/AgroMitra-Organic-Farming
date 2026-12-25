package com.agromitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Username is required")
        @Size(max = 60, message = "Username must be 60 characters or fewer")
        String username,

        @NotBlank(message = "Password is required")
        @Size(max = 120, message = "Password must be 120 characters or fewer")
        String password
) {
}
