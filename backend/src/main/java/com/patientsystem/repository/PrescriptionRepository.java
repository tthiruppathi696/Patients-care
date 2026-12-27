package com.patientsystem.repository;

import com.patientsystem.entity.Prescription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    /** All medicine rows of an appointment, in the order they were prescribed. */
    List<Prescription> findByAppointment_AppointmentIdOrderByPrescriptionIdAsc(Long appointmentId);
}