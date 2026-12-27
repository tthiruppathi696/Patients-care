package com.patientsystem.service;

import com.patientsystem.dto.AppointmentRequest;
import com.patientsystem.dto.AppointmentResponse;
import com.patientsystem.dto.AvailableSlotsResponse;
import com.patientsystem.dto.PageResponse;
import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Doctor;
import com.patientsystem.entity.Patient;
import com.patientsystem.entity.PatientStatus;
import com.patientsystem.entity.UserStatus;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ConflictException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.AppointmentRepository;
import com.patientsystem.repository.DoctorRepository;
import com.patientsystem.repository.PatientRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    // Working hours and slot length (defaults: 09:00 to 17:00, 30-minute slots).
    private final LocalTime workStart;
    private final LocalTime workEnd;
    private final int slotMinutes;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository,
                              @Value("${app.appointment.start-time:09:00}") String startTime,
                              @Value("${app.appointment.end-time:17:00}") String endTime,
                              @Value("${app.appointment.slot-minutes:30}") int slotMinutes) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.workStart = LocalTime.parse(startTime);
        this.workEnd = LocalTime.parse(endTime);
        this.slotMinutes = slotMinutes;
    }

    // ------------------------------------------------------------------ booking

    /** Books an appointment after checking the slot, the date, the patient, the doctor and conflicts. */
    @Transactional
    public AppointmentResponse book(AppointmentRequest request) {
        LocalTime time = request.appointmentTime();
        LocalDate date = request.appointmentDate();

        if (!isValidSlot(time)) {
            List<LocalTime> slots = allSlots();
            throw new BadRequestException("Appointment time must be a " + slotMinutes
                    + "-minute slot between " + workStart.format(TIME_FORMAT) + " and "
                    + workEnd.format(TIME_FORMAT) + " (the last slot starts at "
                    + slots.get(slots.size() - 1).format(TIME_FORMAT) + ")");
        }

        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            throw new BadRequestException("Appointment date cannot be in the past");
        }
        if (date.isEqual(today) && !time.isAfter(LocalTime.now())) {
            throw new BadRequestException("This time slot has already passed");
        }

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.patientId()));
        if (patient.getStatus() != PatientStatus.ACTIVE) {
            throw new BadRequestException("Patient is inactive and cannot be booked");
        }

        Doctor doctor = findDoctor(request.doctorId());
        if (doctor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("Doctor is inactive and cannot be booked");
        }

        // A doctor cannot have two non-cancelled appointments at the same date and time.
        boolean taken = appointmentRepository
                .existsByDoctor_DoctorIdAndAppointmentDateAndAppointmentTimeAndAppointmentStatusNot(
                        doctor.getDoctorId(), date, time, AppointmentStatus.CANCELLED);
        if (taken) {
            throw new ConflictException(doctor.getDoctorName() + " is already booked at "
                    + time.format(TIME_FORMAT) + " on " + date);
        }

        // A patient cannot be in two places at once: no two non-cancelled appointments at the same date and time.
        boolean patientBusy = appointmentRepository
                .existsByPatient_PatientIdAndAppointmentDateAndAppointmentTimeAndAppointmentStatusNot(
                        patient.getPatientId(), date, time, AppointmentStatus.CANCELLED);
        if (patientBusy) {
            throw new ConflictException("This patient already has an appointment at "
                    + time.format(TIME_FORMAT) + " on " + date);
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setAppointmentStatus(AppointmentStatus.SCHEDULED);

        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    // ------------------------------------------------------------------ availability

    /** Free slots for a doctor on a date. Past dates have none; for today only future slots are returned. */
    @Transactional(readOnly = true)
    public AvailableSlotsResponse availableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = findDoctor(doctorId);
        if (doctor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("Doctor is inactive");
        }

        List<String> free = new ArrayList<>();
        LocalDate today = LocalDate.now();

        if (!date.isBefore(today)) {
            Set<LocalTime> booked = new HashSet<>(
                    appointmentRepository.findBookedTimes(doctorId, date, AppointmentStatus.CANCELLED));
            LocalTime now = LocalTime.now();

            for (LocalTime slot : allSlots()) {
                if (booked.contains(slot)) {
                    continue;
                }
                if (date.isEqual(today) && !slot.isAfter(now)) {
                    continue;
                }
                free.add(slot.format(TIME_FORMAT));
            }
        }
        return new AvailableSlotsResponse(doctor.getDoctorId(), doctor.getDoctorName(), date, free);
    }

    // ------------------------------------------------------------------ list

    /**
     * Lists appointments, sorted by date and time. If doctorUsername is given, only that doctor's
     * appointments are returned (used for the Doctor role, taken from the token).
     */
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> list(LocalDate date, AppointmentStatus status,
                                                  String doctorUsername, int page, int size) {
        Specification<Appointment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (date != null) {
                predicates.add(cb.equal(root.get("appointmentDate"), date));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("appointmentStatus"), status));
            }
            if (doctorUsername != null) {
                predicates.add(cb.equal(root.get("doctor").get("user").get("username"), doctorUsername));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        int safePage = Math.max(page, 0);
        int safeSize = size < 1 ? 10 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("appointmentDate", "appointmentTime"));

        Page<Appointment> result = appointmentRepository.findAll(spec, pageable);
        return PageResponse.from(result.map(AppointmentResponse::from));
    }

    // ------------------------------------------------------------------ status changes

    /**
     * Changes the status of an appointment.
     *  - Receptionist / Admin: SCHEDULED -> WAITING, and SCHEDULED or WAITING -> CANCELLED.
     *  - Doctor (own appointments only): WAITING -> COMPLETED.
     * Any other change is rejected with 400. A Doctor touching another doctor's appointment gets 403.
     */
    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus,
                                            String username, boolean isDoctor) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        AppointmentStatus current = appointment.getAppointmentStatus();

        if (isDoctor) {
            if (!appointment.getDoctor().getUser().getUsername().equals(username)) {
                throw new AccessDeniedException("You can only update your own appointments");
            }
            boolean allowed = current == AppointmentStatus.WAITING && newStatus == AppointmentStatus.COMPLETED;
            if (!allowed) {
                throw new BadRequestException(
                        "Doctors can only change an appointment from WAITING to COMPLETED (current status: "
                                + current + ")");
            }
        } else {
            boolean toWaiting = current == AppointmentStatus.SCHEDULED
                    && newStatus == AppointmentStatus.WAITING;
            boolean toCancelled = (current == AppointmentStatus.SCHEDULED || current == AppointmentStatus.WAITING)
                    && newStatus == AppointmentStatus.CANCELLED;
            if (!toWaiting && !toCancelled) {
                throw new BadRequestException("Invalid status change from " + current + " to " + newStatus
                        + ". Allowed: SCHEDULED to WAITING, and SCHEDULED or WAITING to CANCELLED"
                        + " (only the doctor can mark an appointment COMPLETED)");
            }
        }

        appointment.setAppointmentStatus(newStatus);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    // ------------------------------------------------------------------ helpers

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
    }

    /** All slot start times of a working day, for example 09:00, 09:30 ... 16:30. */
    private List<LocalTime> allSlots() {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime t = workStart;
        while (!t.plusMinutes(slotMinutes).isAfter(workEnd)) {
            slots.add(t);
            t = t.plusMinutes(slotMinutes);
        }
        return slots;
    }

    private boolean isValidSlot(LocalTime time) {
        return time.getSecond() == 0 && time.getNano() == 0 && allSlots().contains(time);
    }
}