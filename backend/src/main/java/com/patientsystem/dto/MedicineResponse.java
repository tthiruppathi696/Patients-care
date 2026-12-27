package com.patientsystem.dto;

import com.patientsystem.entity.Prescription;
import java.time.LocalDate;

public record MedicineResponse(Long prescriptionId, String medicineDetails, String dosage,
                               String instructions, LocalDate prescriptionDate) {

    public static MedicineResponse from(Prescription p) {
        return new MedicineResponse(p.getPrescriptionId(), p.getMedicineDetails(), p.getDosage(),
                p.getInstructions(), p.getPrescriptionDate());
    }
}