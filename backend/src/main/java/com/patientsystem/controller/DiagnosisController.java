package com.patientsystem.controller;

import com.patientsystem.dto.DiagnosisRequest;
import com.patientsystem.dto.DiagnosisResponse;
import com.patientsystem.dto.DiagnosisUpdateRequest;
import com.patientsystem.service.DiagnosisService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Diagnosis and treatment records. Doctor only. The doctor is identified from the token. */
@RestController
@RequestMapping("/api/diagnoses")
@PreAuthorize("hasRole('DOCTOR')")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DiagnosisResponse create(@Valid @RequestBody DiagnosisRequest request,
                                    Authentication authentication) {
        return diagnosisService.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    public DiagnosisResponse update(@PathVariable Long id,
                                    @Valid @RequestBody DiagnosisUpdateRequest request,
                                    Authentication authentication) {
        return diagnosisService.update(id, request, authentication.getName());
    }
}