package com.patientsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Creates the doctor login (username and password) and the doctor profile together. */
public record DoctorCreateRequest(

        @NotBlank(message = "Username is required")
        @Size(max = 100, message = "Username must be at most 100 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be 6 to 100 characters")
        String password,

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