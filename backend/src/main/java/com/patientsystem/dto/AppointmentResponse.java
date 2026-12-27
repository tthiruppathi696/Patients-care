package com.patientsystem.dto;

import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** An appointment with the patient and doctor names included, so list screens need no extra calls. */
public record AppointmentResponse(
        Long appointmentId,
        Long patientId,
        String patientCode,
        String patientName,
        Long doctorId,
        String doctorName,
        String specialization,
        LocalDate appointmentDate,
        String appointmentTime,
        AppointmentStatus appointmentStatus) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getAppointmentId(),
                a.getPatient().getPatientId(),
                a.getPatient().getPatientCode(),
                a.getPatient().getPatientName(),
                a.getDoctor().getDoctorId(),
                a.getDoctor().getDoctorName(),
                a.getDoctor().getSpecialization(),
                a.getAppointmentDate(),
                a.getAppointmentTime().format(TIME_FORMAT),
                a.getAppointmentStatus());
    }
}