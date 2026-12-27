package com.patientsystem.dto;

import java.util.List;

/** Receptionist dashboard. waitingPatients counts today's appointments with status WAITING. */
public record ReceptionistDashboardResponse(
        long todaysRegistrations,
        long todaysAppointments,
        long waitingPatients,
        long totalRegistrations,
        List<PatientResponse> recentRegistrations,
        List<AppointmentResponse> upcomingAppointments) implements DashboardResponse {
}