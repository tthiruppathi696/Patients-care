package com.patientsystem.repository;

import com.patientsystem.entity.Appointment;
import com.patientsystem.entity.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    /** True if the doctor already has an appointment at this date and time whose status is NOT the given one (CANCELLED). */
    boolean existsByDoctor_DoctorIdAndAppointmentDateAndAppointmentTimeAndAppointmentStatusNot(
            Long doctorId, LocalDate date, LocalTime time, AppointmentStatus status);

    /** True if the patient already has an appointment at this date and time whose status is NOT the given one (CANCELLED). */
    boolean existsByPatient_PatientIdAndAppointmentDateAndAppointmentTimeAndAppointmentStatusNot(
            Long patientId, LocalDate date, LocalTime time, AppointmentStatus status);

    /** Times already taken by the doctor on a date (cancelled appointments do not count). */
    @Query("select a.appointmentTime from Appointment a "
            + "where a.doctor.doctorId = :doctorId "
            + "and a.appointmentDate = :date "
            + "and a.appointmentStatus <> :status")
    List<LocalTime> findBookedTimes(@Param("doctorId") Long doctorId,
                                    @Param("date") LocalDate date,
                                    @Param("status") AppointmentStatus status);
}