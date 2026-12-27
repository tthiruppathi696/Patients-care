package com.patientsystem.dto;

import com.patientsystem.entity.Doctor;
import com.patientsystem.entity.UserStatus;

/**
 * What the API returns about a doctor. userId is the id to use with
 * PATCH /api/users/{id}/status to activate or deactivate the doctor's login.
 */
public record DoctorResponse(
        Long doctorId,
        Long userId,
        String username,
        String doctorName,
        String specialization,
        String contact,
        String email,
        UserStatus loginStatus) {

    public static DoctorResponse from(Doctor d) {
        return new DoctorResponse(d.getDoctorId(), d.getUser().getUserId(), d.getUser().getUsername(),
                d.getDoctorName(), d.getSpecialization(), d.getContact(), d.getEmail(),
                d.getUser().getStatus());
    }
}