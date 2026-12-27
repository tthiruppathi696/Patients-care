package com.patientsystem.dto;

import java.util.List;
import java.util.Map;

/**
 * Admin dashboard. appointmentStats counts all appointments by status.
 * recentAppointments is the "system activity summary": the most recently booked appointments.
 */
public record AdminDashboardResponse(
        long totalPatients,
        long totalDoctors,
        long totalReceptionists,
        long todaysAppointments,
        List<PatientResponse> recentRegistrations,
        Map<String, Long> appointmentStats,
        List<AppointmentResponse> recentAppointments) implements DashboardResponse {
}