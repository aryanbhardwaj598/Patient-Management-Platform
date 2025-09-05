package com.pm.appointmentservice.repository;

import com.pm.appointmentservice.entity.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {
    
    List<DoctorAvailability> findByDoctorId(Long doctorId);
    
    List<DoctorAvailability> findByDoctorIdAndAvailableDate(Long doctorId, LocalDate date);
    
    @Query("SELECT da FROM DoctorAvailability da WHERE da.doctorId = :doctorId AND da.availableDate BETWEEN :startDate AND :endDate AND da.isAvailable = true")
    List<DoctorAvailability> findByDoctorIdAndDateRange(@Param("doctorId") Long doctorId, 
                                                       @Param("startDate") LocalDate startDate, 
                                                       @Param("endDate") LocalDate endDate);
    
    @Query("SELECT da FROM DoctorAvailability da WHERE da.doctorId = :doctorId AND da.availableDate >= :date AND da.isAvailable = true ORDER BY da.availableDate, da.startTime")
    List<DoctorAvailability> findUpcomingAvailability(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);
    
    boolean existsByDoctorIdAndAvailableDateAndIsAvailableTrue(Long doctorId, LocalDate date);
}
