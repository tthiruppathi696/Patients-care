package com.patientsystem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** A doctor prescribes one or more medicines for an appointment. */
public record PrescriptionRequest(

        @NotNull(message = "Appointment id is required")
        Long appointmentId,

        @NotEmpty(message = "At least one medicine is required")
        @Size(max = 20, message = "A prescription can have at most 20 medicines")
        List<@Valid MedicineRequest> medicines) {
}