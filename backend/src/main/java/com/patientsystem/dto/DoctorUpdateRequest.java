package com.patientsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Updates the doctor profile. The login (username and password) is not changed here. */
public record DoctorUpdateRequest(

        @NotBlank(message = "Doctor name is required")
        @Size(max = 100, message = "Doctor name must be at most 100 characters")
        String doctorName,

        @NotBlank(message = "Specialization is required")
        @Size(max = 100, message = "Specialization must be at most 100 characters")
        String specialization,

        @Pattern(regexp = "^(\\+?[0-9]{7,15})?$", message = "Contact must be 7 to 15 digits, with an optional leading +")
        String contact,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email) {
}