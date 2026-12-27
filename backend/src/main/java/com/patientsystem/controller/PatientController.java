
package com.patientsystem.controller;

import com.patientsystem.dto.PageResponse;
import com.patientsystem.dto.PatientRequest;
import com.patientsystem.dto.PatientResponse;
import com.patientsystem.entity.PatientStatus;
import com.patientsystem.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Patient management.
 * Admin and Receptionist: register, list, view and update patients.
 * Doctor: can only LIST and VIEW patients assigned to them.
 * Deactivate and reactivate: Admin only.
 */
@RestController
@RequestMapping("/api/patients")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse register(@Valid @RequestBody PatientRequest request) {
        return patientService.register(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public PageResponse<PatientResponse> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String disease,
            @RequestParam(defaultValue = "ACTIVE") PatientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");

        String doctorUsername = hasRole(authentication, "ROLE_DOCTOR")
                ? authentication.getName()
                : null;

        return patientService.search(
                search,
                disease,
                status,
                page,
                size,
                isAdmin,
                doctorUsername
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public PatientResponse getById(
            @PathVariable Long id,
            Authentication authentication) {

        String doctorUsername = hasRole(authentication, "ROLE_DOCTOR")
                ? authentication.getName()
                : null;

        return patientService.getById(id, doctorUsername);
    }

    @PutMapping("/{id}")
    public PatientResponse update(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {

        return patientService.update(id, request);
    }

    /** Soft deactivation: patient remains in the database. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse deactivate(
            @PathVariable Long id,
            Authentication authentication) {

        return patientService.deactivate(id, authentication.getName());
    }

    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse reactivate(@PathVariable Long id) {
        return patientService.reactivate(id);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}
