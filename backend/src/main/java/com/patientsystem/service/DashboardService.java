package com.patientsystem.service;

import com.patientsystem.dto.AdminDashboardResponse;
import com.patientsystem.dto.AppointmentResponse;
import com.patientsystem.dto.DashboardResponse;
import com.patientsystem.dto.DoctorDashboardResponse;
import com.patientsystem.dto.PatientResponse;
import com.patientsystem.dto.ReceptionistDashboardResponse;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Role;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.repository.DashboardRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    /** Number of rows shown in every "recent" or "upcoming" list. */
    private static final int LIST_SIZE = 5;

    private final DashboardRepository dashboardRepository;

    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    /**
     * Returns the dashboard for the role in the URL. The role in the URL must match the caller's own role
     * (taken from the token), otherwise the request is refused with 403.
     */
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String pathRole, Role callerRole, String username) {
        Role requested = parseRole(pathRole);
        if (requested != callerRole) {
            throw new AccessDeniedException(
                    "You cannot access the " + requested.name().toLowerCase() + " dashboard");
        }

        return switch (callerRole) {
            case ADMIN -> adminDashboard();
            case RECEPTIONIST -> receptionistDashboard();
            case DOCTOR -> doctorDashboard(username);
        };
    }

    // ------------------------------------------------------------------ one method per dashboard

    private AdminDashboardResponse adminDashboard() {
        LocalDate today = LocalDate.now();

        Map<String, Long> stats = new LinkedHashMap<>();
        for (AppointmentStatus status : AppointmentStatus.values()) {
            stats.put(status.name(), dashboardRepository.countAppointments(null, status, false, null));
        }

        return new AdminDashboardResponse(
                dashboardRepository.countActivePatients(),
                dashboardRepository.countDoctors(),
                dashboardRepository.countActiveReceptionists(),
                dashboardRepository.countAppointments(today, null, true, null),
                dashboardRepository.recentPatients(LIST_SIZE).stream().map(PatientResponse::from).toList(),
                stats,
                dashboardRepository.recentAppointments(LIST_SIZE).stream().map(AppointmentResponse::from).toList());
    }

    private ReceptionistDashboardResponse receptionistDashboard() {
        LocalDate today = LocalDate.now();

        return new ReceptionistDashboardResponse(
                dashboardRepository.countPatientsRegisteredOn(today),
                dashboardRepository.countAppointments(today, null, true, null),
                dashboardRepository.countAppointments(today, AppointmentStatus.WAITING, false, null),
                dashboardRepository.countActivePatients(),
                dashboardRepository.recentPatients(LIST_SIZE).stream().map(PatientResponse::from).toList(),
                dashboardRepository.upcomingAppointments(today, LocalTime.now(), null, LIST_SIZE).stream()
                        .map(AppointmentResponse::from).toList());
    }

    private DoctorDashboardResponse doctorDashboard(String username) {
        LocalDate today = LocalDate.now();

        return new DoctorDashboardResponse(
                dashboardRepository.countAssignedPatients(username),
                dashboardRepository.countAppointments(today, null, true, username),
                dashboardRepository.countAppointments(today, AppointmentStatus.WAITING, false, username),
                dashboardRepository.countAppointments(null, AppointmentStatus.COMPLETED, false, username),
                dashboardRepository.recentCompletedVisits(username, LIST_SIZE).stream()
                        .map(AppointmentResponse::from).toList(),
                dashboardRepository.upcomingAppointments(today, LocalTime.now(), username, LIST_SIZE).stream()
                        .map(AppointmentResponse::from).toList());
    }

    private Role parseRole(String pathRole) {
        try {
            return Role.valueOf(pathRole.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    "Unknown dashboard role '" + pathRole + "'. Use admin, receptionist or doctor");
        }
    }
}