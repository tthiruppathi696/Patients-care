package com.patientsystem.repository;

import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Patient;
import com.patientsystem.entity.PatientStatus;
import com.patientsystem.entity.Role;
import com.patientsystem.entity.UserStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Read-only queries (counts and "recent" lists) used by the three dashboards. */
@Repository
public class DashboardRepository {

    @PersistenceContext
    private EntityManager em;

    // ---------------------------------------------------------------- counts

    public long countActivePatients() {
        return em.createQuery("select count(p) from Patient p where p.status = :status", Long.class)
                .setParameter("status", PatientStatus.ACTIVE)
                .getSingleResult();
    }

    public long countDoctors() {
        return em.createQuery("select count(d) from Doctor d", Long.class).getSingleResult();
    }

    public long countActiveReceptionists() {
        return em.createQuery("select count(u) from User u where u.role = :role and u.status = :status", Long.class)
                .setParameter("role", Role.RECEPTIONIST)
                .setParameter("status", UserStatus.ACTIVE)
                .getSingleResult();
    }

    public long countPatientsRegisteredOn(LocalDate date) {
        return em.createQuery("select count(p) from Patient p where p.registrationDate = :date", Long.class)
                .setParameter("date", date)
                .getSingleResult();
    }

    /**
     * Counts appointments. Every argument is optional (null / false = no filter):
     * a date, an exact status, "exclude CANCELLED", and the login username of a doctor.
     */
    public long countAppointments(LocalDate date, AppointmentStatus status,
                                  boolean excludeCancelled, String doctorUsername) {
        StringBuilder jpql = new StringBuilder("select count(a) from Appointment a where 1 = 1");
        if (date != null) {
            jpql.append(" and a.appointmentDate = :date");
        }
        if (status != null) {
            jpql.append(" and a.appointmentStatus = :status");
        }
        if (excludeCancelled) {
            jpql.append(" and a.appointmentStatus <> :cancelled");
        }
        if (doctorUsername != null) {
            jpql.append(" and a.doctor.user.username = :username");
        }

        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        if (date != null) {
            query.setParameter("date", date);
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        if (excludeCancelled) {
            query.setParameter("cancelled", AppointmentStatus.CANCELLED);
        }
        if (doctorUsername != null) {
            query.setParameter("username", doctorUsername);
        }
        return query.getSingleResult();
    }

    /** Active patients who have at least one non-cancelled appointment with the doctor. */
    public long countAssignedPatients(String doctorUsername) {
        return em.createQuery("select count(distinct a.patient.patientId) from Appointment a "
                        + "where a.doctor.user.username = :username "
                        + "and a.appointmentStatus <> :cancelled "
                        + "and a.patient.status = :patientStatus", Long.class)
                .setParameter("username", doctorUsername)
                .setParameter("cancelled", AppointmentStatus.CANCELLED)
                .setParameter("patientStatus", PatientStatus.ACTIVE)
                .getSingleResult();
    }

    // ---------------------------------------------------------------- lists

    /** The most recently registered active patients. */
    public List<Patient> recentPatients(int limit) {
        return em.createQuery("select p from Patient p where p.status = :status order by p.patientId desc",
                        Patient.class)
                .setParameter("status", PatientStatus.ACTIVE)
                .setMaxResults(limit)
                .getResultList();
    }

    /** The most recently booked appointments (highest id first). */
    public List<Appointment> recentAppointments(int limit) {
        return em.createQuery("select a from Appointment a order by a.appointmentId desc", Appointment.class)
                .setMaxResults(limit)
                .getResultList();
    }

    /** The doctor's most recent COMPLETED appointments. */
    public List<Appointment> recentCompletedVisits(String doctorUsername, int limit) {
        return em.createQuery("select a from Appointment a "
                        + "where a.doctor.user.username = :username and a.appointmentStatus = :status "
                        + "order by a.appointmentDate desc, a.appointmentTime desc", Appointment.class)
                .setParameter("username", doctorUsername)
                .setParameter("status", AppointmentStatus.COMPLETED)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * The next SCHEDULED appointments from now on, soonest first.
     * doctorUsername null = all doctors (Receptionist); otherwise only that doctor's.
     */
    public List<Appointment> upcomingAppointments(LocalDate today, LocalTime now,
                                                  String doctorUsername, int limit) {
        String jpql = "select a from Appointment a where a.appointmentStatus = :status "
                + "and (a.appointmentDate > :today or (a.appointmentDate = :today and a.appointmentTime >= :now)) "
                + (doctorUsername != null ? "and a.doctor.user.username = :username " : "")
                + "order by a.appointmentDate asc, a.appointmentTime asc";

        TypedQuery<Appointment> query = em.createQuery(jpql, Appointment.class)
                .setParameter("status", AppointmentStatus.SCHEDULED)
                .setParameter("today", today)
                .setParameter("now", now);
        if (doctorUsername != null) {
            query.setParameter("username", doctorUsername);
        }
        return query.setMaxResults(limit).getResultList();
    }
}