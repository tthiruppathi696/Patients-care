package com.patientsystem.exception;

/** Duplicate or conflicting data: returned as HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}