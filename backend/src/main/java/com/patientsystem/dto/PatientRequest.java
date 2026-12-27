package com.patientsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Used to register a patient (POST) and to update one (PUT). */
public record PatientRequest(

        @NotBlank(message = "Patient name is required")
        @Size(max = 100, message = "Patient name must be at most 100 characters")
        String patientName,

        @NotNull(message = "Date of birth is required")
        @PastOrPresent(message = "Date of birth cannot be in the future")
        LocalDate dateOfBirth,

        @Pattern(regexp = "(?i)^(male|female|other)?$", message = "Gender must be Male, Female or Other")
        String gender,

        @NotBlank(message = "Contact is required")
        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Contact must be 7 to 15 digits, with an optional leading +")
        String contact,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @Size(max = 255, message = "Address must be at most 255 characters")
        String address) {
}