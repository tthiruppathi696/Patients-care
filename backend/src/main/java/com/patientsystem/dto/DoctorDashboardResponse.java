package com.patientsystem.dto;

import java.util.List;

/** Doctor dashboard. Every number and list covers only this doctor's own appointments and patients. */
public record DoctorDashboardResponse(
        long assignedPatients,
        long todaysAppointments,
        long waitingPatients,
        long completedConsultations,
        List<AppointmentResponse> recentVisits,
        List<AppointmentResponse> upcomingAppointments) implements DashboardResponse {
}