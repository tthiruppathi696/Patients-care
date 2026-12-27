package com.patientsystem.controller;

import com.patientsystem.dto.PatientReport;
import com.patientsystem.entity.Role;
import com.patientsystem.service.ReportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * PDF reports. Every role can download a patient report, but the content depends on the role
 * (see ReportService). A Doctor can only download reports of their own patients.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/patients/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<byte[]> patientReport(@PathVariable Long id, Authentication authentication) {
        // Each user has exactly one authority, for example ROLE_ADMIN.
        String authority = authentication.getAuthorities().iterator().next().getAuthority();
        Role callerRole = Role.valueOf(authority.substring("ROLE_".length()));

        PatientReport report = reportService.patientReport(id, callerRole, authentication.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(report.fileName()).build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(report.content());
    }
}