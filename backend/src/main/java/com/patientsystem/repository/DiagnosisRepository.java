package com.patientsystem.repository;

import com.patientsystem.entity.Diagnosis;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {

    boolean existsByAppointment_AppointmentId(Long appointmentId);

    /** A patient's previous consultations, newest first. */
    List<Diagnosis> findByPatient_PatientIdOrderByCreatedAtDescDiagnosisIdDesc(Long patientId);
}