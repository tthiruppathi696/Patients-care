package com.patientsystem.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.patientsystem.dto.PatientReport;
import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Diagnosis;
import com.patientsystem.entity.MedicalHistory;
import com.patientsystem.entity.Patient;
import com.patientsystem.entity.Prescription;
import com.patientsystem.entity.Role;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.DiagnosisRepository;
import com.patientsystem.repository.MedicalHistoryRepository;
import com.patientsystem.repository.PatientRepository;
import com.patientsystem.repository.ReportRepository;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Builds the PDF report of one patient. The content depends on the caller's role:
 *  - Admin:        patient details + medical history + consultations + prescriptions + appointments
 *  - Doctor:       patient details + medical history + consultations + prescriptions (own patients only)
 *  - Receptionist: basic patient details only
 */
@Service
public class ReportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color LIGHT = new Color(238, 243, 249);

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.BOLD, NAVY);
    private static final Font HEADING_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.BOLD, NAVY);
    private static final Font HEADER_CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.BOLD, Color.WHITE);
    private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.BOLD, Color.BLACK);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font GREY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);

    private final PatientRepository patientRepository;
    private final MedicalHistoryRepository historyRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final ReportRepository reportRepository;

    public ReportService(PatientRepository patientRepository,
                         MedicalHistoryRepository historyRepository,
                         DiagnosisRepository diagnosisRepository,
                         ReportRepository reportRepository) {
        this.patientRepository = patientRepository;
        this.historyRepository = historyRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public PatientReport patientReport(Long patientId, Role callerRole, String username) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + patientId));

        // A Doctor can only get the report of a patient who has an appointment with them.
        if (callerRole == Role.DOCTOR
                && !patientRepository.doctorHasPatient(patientId, username, AppointmentStatus.CANCELLED)) {
            throw new AccessDeniedException("You can only get reports of patients who have an appointment with you");
        }

        boolean includeClinical = callerRole != Role.RECEPTIONIST;
        boolean includeAppointments = callerRole == Role.ADMIN;

        List<MedicalHistory> history = List.of();
        List<Diagnosis> diagnoses = List.of();
        List<Prescription> prescriptions = List.of();
        List<Appointment> appointments = List.of();

        if (includeClinical) {
            history = historyRepository.findByPatient_PatientIdOrderByVisitDateDescHistoryIdDesc(patientId);
            diagnoses = diagnosisRepository.findByPatient_PatientIdOrderByCreatedAtDescDiagnosisIdDesc(patientId);
            prescriptions = reportRepository.prescriptionsOfPatient(patientId);
        }
        if (includeAppointments) {
            appointments = reportRepository.appointmentsOfPatient(patientId);
        }

        byte[] pdf = buildPdf(patient, callerRole, username, includeClinical, includeAppointments,
                history, diagnoses, prescriptions, appointments);
        return new PatientReport("patient-report-" + patient.getPatientCode() + ".pdf", pdf);
    }

    // ------------------------------------------------------------------ PDF building

    private byte[] buildPdf(Patient patient, Role role, String username,
                            boolean includeClinical, boolean includeAppointments,
                            List<MedicalHistory> history, List<Diagnosis> diagnoses,
                            List<Prescription> prescriptions, List<Appointment> appointments) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Patient Report", TITLE_FONT));
            document.add(new Paragraph("Patient Registration and Management System", GREY_FONT));
            document.add(new Paragraph("Generated on " + LocalDateTime.now().format(DATE_TIME_FORMAT)
                    + " by " + username + " (" + role.name() + ")", GREY_FONT));

            // ---- patient details (all roles)
            addHeading(document, "Patient details");
            document.add(detailsTable(patient));

            if (!includeClinical) {
                Paragraph note = new Paragraph(
                        "This report contains basic patient information only.", GREY_FONT);
                note.setSpacingBefore(10);
                document.add(note);
            }

            if (includeClinical) {
                // ---- medical history
                addHeading(document, "Medical history");
                if (history.isEmpty()) {
                    addEmptyNote(document);
                } else {
                    List<String[]> rows = new ArrayList<>();
                    for (MedicalHistory h : history) {
                        rows.add(new String[] {text(h.getVisitDate()), text(h.getDisease()),
                                text(h.getDiagnosis()), text(h.getTreatment())});
                    }
                    document.add(dataTable(new String[] {"Visit date", "Disease", "Diagnosis", "Treatment"},
                            new float[] {1.2f, 1.6f, 2.4f, 2.4f}, rows));
                }

                // ---- consultations (diagnoses)
                addHeading(document, "Consultations");
                if (diagnoses.isEmpty()) {
                    addEmptyNote(document);
                } else {
                    List<String[]> rows = new ArrayList<>();
                    for (Diagnosis d : diagnoses) {
                        rows.add(new String[] {text(d.getAppointment().getAppointmentDate()),
                                text(d.getDoctor().getDoctorName()), text(d.getDiagnosisDetails()),
                                text(d.getTreatmentDetails())});
                    }
                    document.add(dataTable(new String[] {"Date", "Doctor", "Diagnosis", "Treatment"},
                            new float[] {1.2f, 1.6f, 2.4f, 2.4f}, rows));
                }

                // ---- prescriptions
                addHeading(document, "Prescriptions");
                if (prescriptions.isEmpty()) {
                    addEmptyNote(document);
                } else {
                    List<String[]> rows = new ArrayList<>();
                    for (Prescription p : prescriptions) {
                        rows.add(new String[] {text(p.getPrescriptionDate()), text(p.getDoctor().getDoctorName()),
                                text(p.getMedicineDetails()), text(p.getDosage()), text(p.getInstructions())});
                    }
                    document.add(dataTable(new String[] {"Date", "Doctor", "Medicine", "Dosage", "Instructions"},
                            new float[] {1.1f, 1.5f, 2.0f, 1.6f, 1.8f}, rows));
                }
            }

            if (includeAppointments) {
                // ---- appointments (Admin only)
                addHeading(document, "Appointments");
                if (appointments.isEmpty()) {
                    addEmptyNote(document);
                } else {
                    List<String[]> rows = new ArrayList<>();
                    for (Appointment a : appointments) {
                        rows.add(new String[] {text(a.getAppointmentDate()),
                                a.getAppointmentTime().format(TIME_FORMAT),
                                text(a.getDoctor().getDoctorName()), a.getAppointmentStatus().name()});
                    }
                    document.add(dataTable(new String[] {"Date", "Time", "Doctor", "Status"},
                            new float[] {1.4f, 1f, 2.4f, 1.4f}, rows));
                }
            }
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not create the PDF report", e);
        } finally {
            document.close();
        }

        return out.toByteArray();
    }

    private PdfPTable detailsTable(Patient patient) {
        PdfPTable table = new PdfPTable(new float[] {1.3f, 3f});
        table.setWidthPercentage(100);

        int age = Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
        addDetailRow(table, "Patient ID", patient.getPatientCode());
        addDetailRow(table, "Name", patient.getPatientName());
        addDetailRow(table, "Date of birth", patient.getDateOfBirth().format(DATE_FORMAT) + "  (age " + age + ")");
        addDetailRow(table, "Gender", patient.getGender());
        addDetailRow(table, "Contact", patient.getContact());
        addDetailRow(table, "Email", patient.getEmail());
        addDetailRow(table, "Address", patient.getAddress());
        addDetailRow(table, "Registered on", text(patient.getRegistrationDate()));
        addDetailRow(table, "Status", patient.getStatus().name());
        return table;
    }

    private void addDetailRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL_FONT));
        labelCell.setBackgroundColor(LIGHT);
        labelCell.setPadding(4);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value == null || value.isBlank() ? "-" : value, BODY_FONT));
        valueCell.setPadding(4);
        table.addCell(valueCell);
    }

    private PdfPTable dataTable(String[] headers, float[] widths, List<String[]> rows) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_CELL_FONT));
            cell.setBackgroundColor(NAVY);
            cell.setPadding(4);
            table.addCell(cell);
        }
        for (String[] row : rows) {
            for (String value : row) {
                PdfPCell cell = new PdfPCell(new Phrase(value, BODY_FONT));
                cell.setPadding(4);
                table.addCell(cell);
            }
        }
        return table;
    }

    private void addHeading(Document document, String title) throws DocumentException {
        Paragraph heading = new Paragraph(title, HEADING_FONT);
        heading.setSpacingBefore(14);
        heading.setSpacingAfter(4);
        document.add(heading);
    }

    private void addEmptyNote(Document document) throws DocumentException {
        document.add(new Paragraph("No records.", GREY_FONT));
    }

    /** A date shown as "05 Jan 2026", or "-" when empty. */
    private String text(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMAT);
    }

    /** Text shown as is, or "-" when empty. */
    private String text(String value) {
        return (value == null || value.isBlank()) ? "-" : value;
    }
}