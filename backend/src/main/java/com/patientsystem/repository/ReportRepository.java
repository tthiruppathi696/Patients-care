package com.patientsystem.repository;

import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.Prescription;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Read-only queries used to build the patient PDF report. */
@Repository
public class ReportRepository {

    @PersistenceContext
    private EntityManager em;

    /** Every medicine prescribed to the patient, newest prescription first. */
    public List<Prescription> prescriptionsOfPatient(Long patientId) {
        return em.createQuery("select p from Prescription p where p.patient.patientId = :patientId "
                        + "order by p.prescriptionDate desc, p.prescriptionId asc", Prescription.class)
                .setParameter("patientId", patientId)
                .getResultList();
    }

    /** Every appointment of the patient, newest first. */
    public List<Appointment> appointmentsOfPatient(Long patientId) {
        return em.createQuery("select a from Appointment a where a.patient.patientId = :patientId "
                        + "order by a.appointmentDate desc, a.appointmentTime desc", Appointment.class)
                .setParameter("patientId", patientId)
                .getResultList();
    }
}