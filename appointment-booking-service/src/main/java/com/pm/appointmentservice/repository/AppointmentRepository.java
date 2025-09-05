package com.pm.appointmentservice.repository;

import com.pm.appointmentservice.entity.Appointment;
import com.pm.appointmentservice.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    
    List<Appointment> findByPatientId(Long patientId);
    
    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);
    
    List<Appointment> findByDoctorId(Long doctorId);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND DATE(a.appointmentDateTime) = :date")
    List<Appointment> findByDoctorIdAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);
    
    List<Appointment> findByStatus(AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDateTime BETWEEN :startTime AND :endTime")
    List<Appointment> findConflictingAppointments(@Param("doctorId") Long doctorId, 
                                                 @Param("startTime") LocalDateTime startTime, 
                                                 @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDateTime BETWEEN :startTime AND :endTime AND a.status != 'CANCELLED'")
    List<Appointment> findActiveConflictingAppointments(@Param("doctorId") Long doctorId, 
                                                       @Param("startTime") LocalDateTime startTime, 
                                                       @Param("endTime") LocalDateTime endTime);
    
    Optional<Appointment> findByAppointmentIdAndPatientId(String appointmentId, Long patientId);
    
    Optional<Appointment> findByAppointmentIdAndDoctorId(String appointmentId, Long doctorId);
}
