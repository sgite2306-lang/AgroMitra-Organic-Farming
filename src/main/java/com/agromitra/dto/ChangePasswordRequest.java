package com.agromitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        @Size(max = 120, message = "Current password must be 120 characters or fewer")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 10, max = 120, message = "New password must be between 10 and 120 characters")
        String newPassword,

        @NotBlank(message = "Password confirmation is required")
        @Size(max = 120, message = "Password confirmation must be 120 characters or fewer")
        String confirmPassword
) {
}
