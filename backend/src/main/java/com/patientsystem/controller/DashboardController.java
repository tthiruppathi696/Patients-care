package com.patientsystem.controller;

import com.patientsystem.dto.DashboardResponse;
import com.patientsystem.entity.Role;
import com.patientsystem.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/dashboard/{role}: admin, receptionist or doctor.
 * Any logged-in user may call it, but only for their own role (checked in the service).
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public DashboardResponse getDashboard(@PathVariable String role, Authentication authentication) {
        // Each user has exactly one authority, for example ROLE_ADMIN.
        String authority = authentication.getAuthorities().iterator().next().getAuthority();
        Role callerRole = Role.valueOf(authority.substring("ROLE_".length()));
        return dashboardService.getDashboard(role, callerRole, authentication.getName());
    }
}