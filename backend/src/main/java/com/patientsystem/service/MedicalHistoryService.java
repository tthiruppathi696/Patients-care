package com.patientsystem.service;

import com.patientsystem.dto.DiagnosisResponse;
import com.patientsystem.dto.MedicalHistoryEntryResponse;
import com.patientsystem.dto.MedicalHistoryRequest;
import com.patientsystem.dto.MedicalHistoryResponse;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.MedicalHistory;
import com.patientsystem.entity.Patient;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.DiagnosisRepository;
import com.patientsystem.repository.MedicalHistoryRepository;
import com.patientsystem.repository.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicalHistoryService {

    private final MedicalHistoryRepository historyRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final PatientRepository patientRepository;

    public MedicalHistoryService(MedicalHistoryRepository historyRepository,
                                 DiagnosisRepository diagnosisRepository,
                                 PatientRepository patientRepository) {
        this.historyRepository = historyRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.patientRepository = patientRepository;
    }

    /**
     * Returns the history entries and the previous consultations of a patient.
     * doctorUsername is given for the Doctor role: the doctor must have an appointment with the patient.
     * It is null for Admin, who can view any patient.
     */
    @Transactional(readOnly = true)
    public MedicalHistoryResponse getHistory(Long patientId, String doctorUsername) {
        Patient patient = findPatient(patientId);
        checkDoctorAccess(patientId, doctorUsername);

        List<MedicalHistoryEntryResponse> history = historyRepository
                .findByPatient_PatientIdOrderByVisitDateDescHistoryIdDesc(patientId).stream()
                .map(MedicalHistoryEntryResponse::from)
                .toList();

        List<DiagnosisResponse> consultations = diagnosisRepository
                .findByPatient_PatientIdOrderByCreatedAtDescDiagnosisIdDesc(patientId).stream()
                .map(DiagnosisResponse::from)
                .toList();

        return new MedicalHistoryResponse(patient.getPatientId(), patient.getPatientCode(),
                patient.getPatientName(), history, consultations);
    }

    /** A doctor adds a history entry for a patient who has an appointment with them. */
    @Transactional
    public MedicalHistoryEntryResponse addEntry(Long patientId, MedicalHistoryRequest request,
                                                String doctorUsername) {
        Patient patient = findPatient(patientId);
        checkDoctorAccess(patientId, doctorUsername);

        MedicalHistory entry = new MedicalHistory();
        entry.setPatient(patient);
        entry.setDisease(request.disease().trim());
        entry.setDiagnosis(blankToNull(request.diagnosis()));
        entry.setTreatment(blankToNull(request.treatment()));
        entry.setVisitDate(request.visitDate() != null ? request.visitDate() : LocalDate.now());

        return MedicalHistoryEntryResponse.from(historyRepository.save(entry));
    }

    // ------------------------------------------------------------------ helpers

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    private void checkDoctorAccess(Long patientId, String doctorUsername) {
        if (doctorUsername != null
                && !patientRepository.doctorHasPatient(patientId, doctorUsername, AppointmentStatus.CANCELLED)) {
            throw new AccessDeniedException("You can only access patients who have an appointment with you");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}