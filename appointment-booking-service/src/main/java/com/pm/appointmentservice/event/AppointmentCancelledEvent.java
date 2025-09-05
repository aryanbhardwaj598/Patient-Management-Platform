package com.pm.appointmentservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentCancelledEvent {
    private String appointmentId;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime originalDateTime;
    private String eventType;
    private LocalDateTime timestamp;
    private String reason;
}
