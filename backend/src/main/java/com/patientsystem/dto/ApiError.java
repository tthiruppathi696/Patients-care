package com.patientsystem.dto;

/** The one JSON error format used by every error response. */
public record ApiError(String timestamp, int status, String error, String message, String path) {
}