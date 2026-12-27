package com.patientsystem.controller;

import com.patientsystem.dto.MedicalHistoryEntryResponse;
import com.patientsystem.dto.MedicalHistoryRequest;
import com.patientsystem.dto.MedicalHistoryResponse;
import com.patientsystem.service.MedicalHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Medical history. Admin can view any patient; a Doctor can view and add entries only for
 * patients who have an appointment with them. Receptionists have no access.
 */
@RestController
@RequestMapping("/api/patients/{patientId}/medical-history")
public class MedicalHistoryController {

    private final MedicalHistoryService medicalHistoryService;

    public MedicalHistoryController(MedicalHistoryService medicalHistoryService) {
        this.medicalHistoryService = medicalHistoryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public MedicalHistoryResponse getHistory(@PathVariable Long patientId, Authentication authentication) {
        return medicalHistoryService.getHistory(patientId, doctorUsernameOrNull(authentication));
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalHistoryEntryResponse addEntry(@PathVariable Long patientId,
                                                @Valid @RequestBody MedicalHistoryRequest request,
                                                Authentication authentication) {
        return medicalHistoryService.addEntry(patientId, request, authentication.getName());
    }

    /** The username for a Doctor (to enforce "own patients only"), or null for Admin. */
    private String doctorUsernameOrNull(Authentication authentication) {
        boolean isDoctor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));
        return isDoctor ? authentication.getName() : null;
    }
}