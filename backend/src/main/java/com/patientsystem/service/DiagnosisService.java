package com.patientsystem.service;

import com.patientsystem.dto.DiagnosisRequest;
import com.patientsystem.dto.DiagnosisResponse;
import com.patientsystem.dto.DiagnosisUpdateRequest;
import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Diagnosis;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ConflictException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.AppointmentRepository;
import com.patientsystem.repository.DiagnosisRepository;
import java.time.LocalDateTime;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;
    private final AppointmentRepository appointmentRepository;

    public DiagnosisService(DiagnosisRepository diagnosisRepository,
                            AppointmentRepository appointmentRepository) {
        this.diagnosisRepository = diagnosisRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Records the diagnosis of an appointment. Rules: it must be the doctor's own appointment,
     * the status must be WAITING or COMPLETED, and there is only one diagnosis per appointment.
     */
    @Transactional
    public DiagnosisResponse create(DiagnosisRequest request, String doctorUsername) {
        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with id " + request.appointmentId()));

        if (!appointment.getDoctor().getUser().getUsername().equals(doctorUsername)) {
            throw new AccessDeniedException("You can only add a diagnosis for your own appointments");
        }

        AppointmentStatus status = appointment.getAppointmentStatus();
        if (status != AppointmentStatus.WAITING && status != AppointmentStatus.COMPLETED) {
            throw new BadRequestException(
                    "A diagnosis can only be added when the appointment is WAITING or COMPLETED (current status: "
                            + status + ")");
        }

        if (diagnosisRepository.existsByAppointment_AppointmentId(appointment.getAppointmentId())) {
            throw new ConflictException(
                    "A diagnosis already exists for this appointment. Update it instead (PUT /api/diagnoses/{id})");
        }

        Diagnosis diagnosis = new Diagnosis();
        diagnosis.setAppointment(appointment);
        diagnosis.setPatient(appointment.getPatient());
        diagnosis.setDoctor(appointment.getDoctor());
        diagnosis.setDiagnosisDetails(request.diagnosisDetails().trim());
        diagnosis.setTreatmentDetails(blankToNull(request.treatmentDetails()));

        return DiagnosisResponse.from(diagnosisRepository.save(diagnosis));
    }

    /** The same doctor can update their diagnosis and treatment later. */
    @Transactional
    public DiagnosisResponse update(Long id, DiagnosisUpdateRequest request, String doctorUsername) {
        Diagnosis diagnosis = diagnosisRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis not found with id " + id));

        if (!diagnosis.getDoctor().getUser().getUsername().equals(doctorUsername)) {
            throw new AccessDeniedException("You can only update your own diagnoses");
        }

        diagnosis.setDiagnosisDetails(request.diagnosisDetails().trim());
        diagnosis.setTreatmentDetails(blankToNull(request.treatmentDetails()));
        diagnosis.setUpdatedAt(LocalDateTime.now());

        return DiagnosisResponse.from(diagnosisRepository.save(diagnosis));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}