package com.patientsystem.dto;

import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.Prescription;
import java.time.LocalDate;
import java.util.List;

/** The medicines of one appointment, grouped together (each medicine is one database row). */
public record PrescriptionResponse(
        Long appointmentId,
        LocalDate appointmentDate,
        Long patientId,
        String patientCode,
        String patientName,
        Long doctorId,
        String doctorName,
        List<MedicineResponse> medicines) {

    public static PrescriptionResponse from(Appointment a, List<Prescription> rows) {
        return new PrescriptionResponse(
                a.getAppointmentId(),
                a.getAppointmentDate(),
                a.getPatient().getPatientId(),
                a.getPatient().getPatientCode(),
                a.getPatient().getPatientName(),
                a.getDoctor().getDoctorId(),
                a.getDoctor().getDoctorName(),
                rows.stream().map(MedicineResponse::from).toList());
    }
}