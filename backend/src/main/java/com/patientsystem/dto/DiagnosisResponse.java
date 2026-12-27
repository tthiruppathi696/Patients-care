package com.patientsystem.dto;

import com.patientsystem.entity.Diagnosis;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A consultation record. Used for new/updated diagnoses and for "previous consultations". */
public record DiagnosisResponse(
        Long diagnosisId,
        Long appointmentId,
        LocalDate appointmentDate,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        String diagnosisDetails,
        String treatmentDetails,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static DiagnosisResponse from(Diagnosis d) {
        return new DiagnosisResponse(
                d.getDiagnosisId(),
                d.getAppointment().getAppointmentId(),
                d.getAppointment().getAppointmentDate(),
                d.getPatient().getPatientId(),
                d.getPatient().getPatientName(),
                d.getDoctor().getDoctorId(),
                d.getDoctor().getDoctorName(),
                d.getDiagnosisDetails(),
                d.getTreatmentDetails(),
                d.getCreatedAt(),
                d.getUpdatedAt());
    }
}