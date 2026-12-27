package com.patientsystem.exception;

/** Business rule broken by the request: returned as HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}