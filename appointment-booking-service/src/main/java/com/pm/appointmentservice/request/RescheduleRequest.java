package com.pm.appointmentservice.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RescheduleRequest {
    
    @NotNull(message = "New appointment date and time is required")
    @Future(message = "New appointment must be scheduled in the future")
    private LocalDateTime newAppointmentDateTime;
    
    @NotNull(message = "Duration is required")
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 240, message = "Duration cannot exceed 240 minutes")
    private Integer durationMinutes;
    
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}
