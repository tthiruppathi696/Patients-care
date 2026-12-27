package com.patientsystem.dto;

import com.patientsystem.entity.Patient;
import com.patientsystem.entity.PatientStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/** What the API returns about a patient. Age is calculated from the date of birth. */
public record PatientResponse(
        Long patientId,
        String patientCode,
        String patientName,
        LocalDate dateOfBirth,
        int age,
        String gender,
        String contact,
        String email,
        String address,
        LocalDate registrationDate,
        PatientStatus status,
        LocalDateTime deactivatedAt) {

    public static PatientResponse from(Patient p) {
        int age = Period.between(p.getDateOfBirth(), LocalDate.now()).getYears();
        return new PatientResponse(p.getPatientId(), p.getPatientCode(), p.getPatientName(),
                p.getDateOfBirth(), age, p.getGender(), p.getContact(), p.getEmail(), p.getAddress(),
                p.getRegistrationDate(), p.getStatus(), p.getDeactivatedAt());
    }
}