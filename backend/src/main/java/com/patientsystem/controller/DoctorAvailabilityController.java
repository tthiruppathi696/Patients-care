package com.patientsystem.controller;

import com.patientsystem.dto.AvailableSlotsResponse;
import com.patientsystem.service.AppointmentService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Free appointment slots for a doctor. Used by the Receptionist (and Admin) when booking. */
@RestController
@RequestMapping("/api/doctors")
public class DoctorAvailabilityController {

    private final AppointmentService appointmentService;

    public DoctorAvailabilityController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/{id}/available-slots")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public AvailableSlotsResponse availableSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.availableSlots(id, date);
    }
}