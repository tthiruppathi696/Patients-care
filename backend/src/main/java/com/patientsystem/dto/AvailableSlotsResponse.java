package com.patientsystem.dto;

import java.time.LocalDate;
import java.util.List;

/** Free slot start times ("HH:mm") for one doctor on one date. */
public record AvailableSlotsResponse(Long doctorId, String doctorName, LocalDate date, List<String> availableSlots) {
}