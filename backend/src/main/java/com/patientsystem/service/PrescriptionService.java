package com.patientsystem.service;

import com.patientsystem.dto.MedicineRequest;
import com.patientsystem.dto.PrescriptionRequest;
import com.patientsystem.dto.PrescriptionResponse;
import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Prescription;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.AppointmentRepository;
import com.patientsystem.repository.PrescriptionRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                               AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Saves one row per medicine, all in ONE transaction (all rows are saved or none).
     * Rules: it must be the doctor's own appointment, and its status must be WAITING or COMPLETED.
     * Prescriptions are create/view only; a forgotten medicine can be added with another request.
     */
    @Transactional
    public PrescriptionResponse create(PrescriptionRequest request, String doctorUsername) {
        Appointment appointment = findAppointment(request.appointmentId());

        if (!appointment.getDoctor().getUser().getUsername().equals(doctorUsername)) {
            throw new AccessDeniedException("You can only prescribe for your own appointments");
        }

        AppointmentStatus status = appointment.getAppointmentStatus();
        if (status != AppointmentStatus.WAITING && status != AppointmentStatus.COMPLETED) {
            throw new BadRequestException(
                    "A prescription can only be created when the appointment is WAITING or COMPLETED (current status: "
                            + status + ")");
        }

        List<Prescription> rows = new ArrayList<>();
        for (MedicineRequest medicine : request.medicines()) {
            Prescription row = new Prescription();
            row.setPatient(appointment.getPatient());
            row.setDoctor(appointment.getDoctor());
            row.setAppointment(appointment);
            row.setMedicineDetails(medicine.medicineDetails().trim());
            row.setDosage(blankToNull(medicine.dosage()));
            row.setInstructions(blankToNull(medicine.instructions()));
            rows.add(row);
        }

        return PrescriptionResponse.from(appointment, prescriptionRepository.saveAll(rows));
    }

    /**
     * Returns the medicines of an appointment. doctorUsername is given for the Doctor role
     * (own appointments only) and is null for Admin.
     */
    @Transactional(readOnly = true)
    public PrescriptionResponse getByAppointment(Long appointmentId, String doctorUsername) {
        Appointment appointment = findAppointment(appointmentId);

        if (doctorUsername != null
                && !appointment.getDoctor().getUser().getUsername().equals(doctorUsername)) {
            throw new AccessDeniedException("You can only view prescriptions of your own appointments");
        }

        return PrescriptionResponse.from(appointment,
                prescriptionRepository.findByAppointment_AppointmentIdOrderByPrescriptionIdAsc(appointmentId));
    }

    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}