package com.patientsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required") String oldPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 6, max = 100, message = "New password must be 6 to 100 characters") String newPassword) {
}