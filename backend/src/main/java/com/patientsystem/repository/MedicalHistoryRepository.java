package com.patientsystem.repository;

import com.patientsystem.entity.MedicalHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Long> {

    /** Newest visit first. */
    List<MedicalHistory> findByPatient_PatientIdOrderByVisitDateDescHistoryIdDesc(Long patientId);
}