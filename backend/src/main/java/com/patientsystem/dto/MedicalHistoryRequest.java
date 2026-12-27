package com.patientsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** A doctor adds a past condition or treatment to a patient's medical history. */
public record MedicalHistoryRequest(

        @NotBlank(message = "Disease is required")
        @Size(max = 150, message = "Disease must be at most 150 characters")
        String disease,

        @Size(max = 2000, message = "Diagnosis must be at most 2000 characters")
        String diagnosis,

        @Size(max = 2000, message = "Treatment must be at most 2000 characters")
        String treatment,

        @PastOrPresent(message = "Visit date cannot be in the future")
        LocalDate visitDate) {
}