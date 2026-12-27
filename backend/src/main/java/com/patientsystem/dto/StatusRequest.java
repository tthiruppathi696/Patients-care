package com.patientsystem.dto;

import com.patientsystem.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Status is required") UserStatus status) {
}