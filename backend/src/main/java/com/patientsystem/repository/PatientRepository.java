
package com.patientsystem.repository;

import com.patientsystem.entity.AppointmentStatus;
import com.patientsystem.entity.Patient;
import com.patientsystem.entity.PatientStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Patients with the same name, date of birth and contact. */
    @Query("select p from Patient p "
            + "where lower(p.patientName) = lower(:name) "
            + "and p.dateOfBirth = :dob "
            + "and p.contact = :contact")
    List<Patient> findDuplicates(@Param("name") String name,
                                 @Param("dob") LocalDate dob,
                                 @Param("contact") String contact);

    /**
     * Search by Patient ID, name or contact, with an optional disease filter.
     */
    @Query("select p from Patient p "
            + "where p.status = :status "
            + "and (:search = '' "
            + "  or lower(p.patientCode) like lower(concat('%', :search, '%')) "
            + "  or lower(p.patientName) like lower(concat('%', :search, '%')) "
            + "  or p.contact like concat('%', :search, '%')) "
            + "and (:disease = '' "
            + "  or exists (select h.historyId from MedicalHistory h "
            + "             where h.patient = p "
            + "             and lower(h.disease) like lower(concat('%', :disease, '%'))) "
            + "  or exists (select d.diagnosisId from Diagnosis d "
            + "             where d.patient = p "
            + "             and lower(d.diagnosisDetails) like lower(concat('%', :disease, '%'))))")
    Page<Patient> search(@Param("search") String search,
                         @Param("disease") String disease,
                         @Param("status") PatientStatus status,
                         Pageable pageable);

    /**
     * Same search and disease filter, but only patients assigned to the doctor.
     */
    @Query("select p from Patient p "
            + "where p.status = :status "
            + "and exists (select a.appointmentId from Appointment a "
            + "            where a.patient = p "
            + "            and a.appointmentStatus <> :cancelled "
            + "            and a.doctor.user.username = :username) "
            + "and (:search = '' "
            + "  or lower(p.patientCode) like lower(concat('%', :search, '%')) "
            + "  or lower(p.patientName) like lower(concat('%', :search, '%')) "
            + "  or p.contact like concat('%', :search, '%')) "
            + "and (:disease = '' "
            + "  or exists (select h.historyId from MedicalHistory h "
            + "             where h.patient = p "
            + "             and lower(h.disease) like lower(concat('%', :disease, '%'))) "
            + "  or exists (select d.diagnosisId from Diagnosis d "
            + "             where d.patient = p "
            + "             and lower(d.diagnosisDetails) like lower(concat('%', :disease, '%'))))")
    Page<Patient> searchForDoctor(@Param("search") String search,
                                  @Param("disease") String disease,
                                  @Param("status") PatientStatus status,
                                  @Param("username") String username,
                                  @Param("cancelled") AppointmentStatus cancelled,
                                  Pageable pageable);

    /** True if the doctor has a non-cancelled appointment with this patient. */
    @Query("select count(a) > 0 from Appointment a "
            + "where a.patient.patientId = :patientId "
            + "and a.doctor.user.username = :username "
            + "and a.appointmentStatus <> :cancelled")
    boolean doctorHasPatient(@Param("patientId") Long patientId,
                             @Param("username") String username,
                             @Param("cancelled") AppointmentStatus cancelled);
}
