package com.pm.appointmentservice.repository;

import com.pm.appointmentservice.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    
    List<TimeSlot> findByDoctorId(Long doctorId);
    
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.doctorId = :doctorId AND ts.startTime BETWEEN :startTime AND :endTime")
    List<TimeSlot> findByDoctorIdAndTimeRange(@Param("doctorId") Long doctorId, 
                                            @Param("startTime") LocalDateTime startTime, 
                                            @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.doctorId = :doctorId AND " +
           "((ts.startTime <= :startTime AND ts.endTime > :startTime) OR " +
           "(ts.startTime < :endTime AND ts.endTime >= :endTime) OR " +
           "(ts.startTime >= :startTime AND ts.endTime <= :endTime)) AND ts.isBooked = true")
    List<TimeSlot> findConflictingSlots(@Param("doctorId") Long doctorId, 
                                      @Param("startTime") LocalDateTime startTime, 
                                      @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.doctorId = :doctorId AND ts.startTime = :startTime AND ts.endTime = :endTime")
    Optional<TimeSlot> findByDoctorIdAndExactTime(@Param("doctorId") Long doctorId, 
                                                @Param("startTime") LocalDateTime startTime, 
                                                @Param("endTime") LocalDateTime endTime);
    
    List<TimeSlot> findByAppointmentId(String appointmentId);
    
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.appointmentId = :appointmentId")
    List<TimeSlot> findByAppointmentIdAndIsBookedTrue(@Param("appointmentId") String appointmentId);
}
