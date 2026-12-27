package com.patientsystem.service;

import com.patientsystem.dto.PageResponse;
import com.patientsystem.dto.PatientRequest;
import com.patientsystem.dto.PatientResponse;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Patient;
import com.patientsystem.entity.PatientStatus;
import com.patientsystem.entity.User;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ConflictException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.PatientRepository;
import com.patientsystem.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    /** Registers a patient and generates the Patient ID (for example PAT2026001). */
    @Transactional
    public PatientResponse register(PatientRequest request) {
        String name = normalizeName(request.patientName());
        String contact = request.contact().trim();

        checkDuplicate(name, request.dateOfBirth(), contact, null);

        Patient patient = new Patient();
        applyValues(patient, request, name, contact);
        patient.setStatus(PatientStatus.ACTIVE);

        patient = patientRepository.save(patient);               // the database id exists after this
        patient.setPatientCode(generatePatientCode(patient.getPatientId()));
        return PatientResponse.from(patient);
    }

    /**
     * Lists patients with an optional search (Patient ID, name or contact) and an optional disease filter,
     * 10 per page by default.
     *  - If doctorUsername is given (Doctor role), only patients with an appointment with that doctor are returned.
     *  - The disease filter is for Admin and Doctor only; a Receptionist using it gets 403.
     */
    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> search(String search, String disease, PatientStatus status,
                                                int page, int size, boolean isAdmin,
                                                String doctorUsername) {
        if (status == PatientStatus.INACTIVE && !isAdmin) {
            throw new AccessDeniedException("Only an Admin can view inactive patients");
        }

        String diseaseText = disease == null ? "" : disease.trim();
        if (!diseaseText.isEmpty() && !isAdmin && doctorUsername == null) {
            throw new AccessDeniedException("Only an Admin or a Doctor can filter patients by disease");
        }

        int safePage = Math.max(page, 0);
        int safeSize = size < 1 ? 10 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "patientId"));

        String text = search == null ? "" : search.trim();
        Page<Patient> result = (doctorUsername == null)
                ? patientRepository.search(text, diseaseText, status, pageable)
                : patientRepository.searchForDoctor(text, diseaseText, status, doctorUsername,
                        AppointmentStatus.CANCELLED, pageable);
        return PageResponse.from(result.map(PatientResponse::from));
    }

    /** A Doctor (doctorUsername given) can only view a patient who has an appointment with them. */
    @Transactional(readOnly = true)
    public PatientResponse getById(Long id, String doctorUsername) {
        Patient patient = findPatient(id);
        if (doctorUsername != null
                && !patientRepository.doctorHasPatient(id, doctorUsername, AppointmentStatus.CANCELLED)) {
            throw new AccessDeniedException("You can only view patients who have an appointment with you");
        }
        return PatientResponse.from(patient);
    }

    @Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = findPatient(id);

        String name = normalizeName(request.patientName());
        String contact = request.contact().trim();

        checkDuplicate(name, request.dateOfBirth(), contact, id);

        applyValues(patient, request, name, contact);
        return PatientResponse.from(patientRepository.save(patient));
    }

    /** "Delete" = soft deactivation. The record and its history stay in the database. */
    @Transactional
    public PatientResponse deactivate(Long id, String adminUsername) {
        Patient patient = findPatient(id);
        if (patient.getStatus() == PatientStatus.INACTIVE) {
            throw new BadRequestException("Patient is already inactive");
        }

        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        patient.setStatus(PatientStatus.INACTIVE);
        patient.setDeactivatedAt(LocalDateTime.now());
        patient.setDeactivatedBy(admin.getUserId());
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse reactivate(Long id) {
        Patient patient = findPatient(id);
        if (patient.getStatus() == PatientStatus.ACTIVE) {
            throw new BadRequestException("Patient is already active");
        }
        patient.setStatus(PatientStatus.ACTIVE);   // deactivated_at / deactivated_by stay as a record
        return PatientResponse.from(patientRepository.save(patient));
    }

    // ------------------------------------------------------------------ helpers

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    /** Same name (ignoring case and extra spaces) + date of birth + contact = duplicate. */
    private void checkDuplicate(String name, LocalDate dob, String contact, Long excludeId) {
        List<Patient> matches = patientRepository.findDuplicates(name, dob, contact);
        for (Patient existing : matches) {
            if (excludeId == null || !existing.getPatientId().equals(excludeId)) {
                String note = existing.getStatus() == PatientStatus.INACTIVE
                        ? " (inactive - ask an Admin to reactivate)" : "";
                throw new ConflictException(
                        "A patient with the same name, date of birth and contact already exists: "
                                + existing.getPatientCode() + note);
            }
        }
    }

    private void applyValues(Patient patient, PatientRequest request, String name, String contact) {
        patient.setPatientName(name);
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(normalizeGender(request.gender()));
        patient.setContact(contact);
        patient.setEmail(blankToNull(request.email()));
        patient.setAddress(blankToNull(request.address()));
    }

    /** PAT + year + id padded to at least 3 digits, for example PAT2026001. */
    private String generatePatientCode(Long patientId) {
        return "PAT" + Year.now().getValue() + String.format("%03d", patientId);
    }

    private String normalizeName(String name) {
        return name.trim().replaceAll("\\s+", " ");
    }

    private String normalizeGender(String gender) {
        if (gender == null || gender.isBlank()) {
            return null;
        }
        String g = gender.trim().toLowerCase();
        return Character.toUpperCase(g.charAt(0)) + g.substring(1);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}