package com.patientsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** A doctor records the diagnosis and treatment of one appointment. */
public record DiagnosisRequest(

        @NotNull(message = "Appointment id is required")
        Long appointmentId,

        @NotBlank(message = "Diagnosis details are required")
        @Size(max = 2000, message = "Diagnosis details must be at most 2000 characters")
        String diagnosisDetails,

        @Size(max = 2000, message = "Treatment details must be at most 2000 characters")
        String treatmentDetails) {
}