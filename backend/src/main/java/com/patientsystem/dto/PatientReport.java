package com.patientsystem.dto;

/** A generated PDF report: the suggested file name and the PDF bytes. */
public record PatientReport(String fileName, byte[] content) {
}