package com.pm.appointmentservice.entity;

import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.enums.AppointmentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {
    
    @Id
    @Column(name = "appointment_id", nullable = false, unique = true)
    private String appointmentId; // Format: APT-XXXXX
    
    @Column(name = "patient_id", nullable = false)
    private Long patientId; // Reference to patient-service
    
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId; // Reference to doctor-service
    
    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;
    
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes; // 30, 45, 60, 120 minutes
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppointmentStatus status; // REQUESTED, CONFIRMED, CANCELLED, COMPLETED
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private AppointmentType type; // CONSULTATION, FOLLOW_UP, EMERGENCY
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
