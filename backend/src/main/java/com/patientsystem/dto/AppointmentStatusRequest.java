package com.patientsystem.dto;

import com.patientsystem.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record AppointmentStatusRequest(@NotNull(message = "Status is required") AppointmentStatus status) {
}