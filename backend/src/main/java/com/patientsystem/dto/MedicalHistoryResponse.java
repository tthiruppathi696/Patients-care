package com.patientsystem.dto;

import java.util.List;

/** The patient's medical history screen: recorded history entries plus previous consultations. */
public record MedicalHistoryResponse(
        Long patientId,
        String patientCode,
        String patientName,
        List<MedicalHistoryEntryResponse> history,
        List<DiagnosisResponse> consultations) {
}