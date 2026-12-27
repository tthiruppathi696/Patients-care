package com.patientsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** One medicine in a prescription. It is saved as one row in the prescriptions table. */
public record MedicineRequest(

        @NotBlank(message = "Medicine details are required")
        @Size(max = 255, message = "Medicine details must be at most 255 characters")
        String medicineDetails,

        @Size(max = 100, message = "Dosage must be at most 100 characters")
        String dosage,

        @Size(max = 1000, message = "Instructions must be at most 1000 characters")
        String instructions) {
}