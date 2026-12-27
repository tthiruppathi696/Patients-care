package com.patientsystem.controller;

import com.patientsystem.dto.AppointmentRequest;
import com.patientsystem.dto.AppointmentResponse;
import com.patientsystem.dto.AppointmentStatusRequest;
import com.patientsystem.dto.PageResponse;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.service.AppointmentService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Appointments. Admin and Receptionist book and see all appointments.
 * A Doctor sees only their own appointments (found from the token, never from the request).
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@Valid @RequestBody AppointmentRequest request) {
        return appointmentService.book(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public PageResponse<AppointmentResponse> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        String doctorUsername = isDoctor(authentication) ? authentication.getName() : null;
        return appointmentService.list(date, status, doctorUsername, page, size);
    }

    /**
     * Changes the status. Receptionist/Admin: WAITING or CANCELLED. Doctor: COMPLETED (own appointments).
     * The rules are checked in the service.
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public AppointmentResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody AppointmentStatusRequest request,
                                            Authentication authentication) {
        return appointmentService.updateStatus(id, request.status(),
                authentication.getName(), isDoctor(authentication));
    }

    private boolean isDoctor(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));
    }
}