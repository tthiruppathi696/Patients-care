package com.patientsystem.entity;

/** Life cycle of an appointment: SCHEDULED -> WAITING -> COMPLETED, or CANCELLED. */
public enum AppointmentStatus {
    SCHEDULED,
    WAITING,
    COMPLETED,
    CANCELLED
}