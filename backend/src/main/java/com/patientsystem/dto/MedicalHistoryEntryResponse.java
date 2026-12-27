package com.patientsystem.dto;

import com.patientsystem.entity.MedicalHistory;
import java.time.LocalDate;

public record MedicalHistoryEntryResponse(Long historyId, String disease, String diagnosis,
                                          String treatment, LocalDate visitDate) {

    public static MedicalHistoryEntryResponse from(MedicalHistory h) {
        return new MedicalHistoryEntryResponse(h.getHistoryId(), h.getDisease(), h.getDiagnosis(),
                h.getTreatment(), h.getVisitDate());
    }
}