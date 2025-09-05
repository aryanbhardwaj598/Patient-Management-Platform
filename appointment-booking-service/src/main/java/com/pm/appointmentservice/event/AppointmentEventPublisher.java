package com.pm.appointmentservice.event;

import com.pm.appointmentservice.entity.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentEventPublisher {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${appointment.events.topic:appointment-events}")
    private String appointmentEventsTopic;
    
    public void publishAppointmentBooked(Appointment appointment) {
        try {
            AppointmentBookedEvent event = AppointmentBookedEvent.builder()
                    .appointmentId(appointment.getAppointmentId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .status(appointment.getStatus().name())
                    .eventType("APPOINTMENT_BOOKED")
                    .timestamp(java.time.LocalDateTime.now())
                    .durationMinutes(appointment.getDurationMinutes())
                    .appointmentType(appointment.getType().name())
                    .notes(appointment.getNotes())
                    .build();
                    
            kafkaTemplate.send(appointmentEventsTopic, event.getAppointmentId(), event);
            log.info("Published appointment booked event for appointmentId: {}", appointment.getAppointmentId());
            
        } catch (Exception e) {
            log.error("Failed to publish appointment booked event for appointmentId: {}", 
                     appointment.getAppointmentId(), e);
        }
    }
    
    public void publishAppointmentCancelled(Appointment appointment, String reason) {
        try {
            AppointmentCancelledEvent event = AppointmentCancelledEvent.builder()
                    .appointmentId(appointment.getAppointmentId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .originalDateTime(appointment.getAppointmentDateTime())
                    .eventType("APPOINTMENT_CANCELLED")
                    .timestamp(java.time.LocalDateTime.now())
                    .reason(reason)
                    .build();
                    
            kafkaTemplate.send(appointmentEventsTopic, event.getAppointmentId(), event);
            log.info("Published appointment cancelled event for appointmentId: {}", appointment.getAppointmentId());
            
        } catch (Exception e) {
            log.error("Failed to publish appointment cancelled event for appointmentId: {}", 
                     appointment.getAppointmentId(), e);
        }
    }
    
    public void publishAppointmentRescheduled(Appointment appointment, java.time.LocalDateTime originalDateTime, String reason) {
        try {
            AppointmentRescheduledEvent event = AppointmentRescheduledEvent.builder()
                    .appointmentId(appointment.getAppointmentId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .originalDateTime(originalDateTime)
                    .newDateTime(appointment.getAppointmentDateTime())
                    .eventType("APPOINTMENT_RESCHEDULED")
                    .timestamp(java.time.LocalDateTime.now())
                    .reason(reason)
                    .build();
                    
            kafkaTemplate.send(appointmentEventsTopic, event.getAppointmentId(), event);
            log.info("Published appointment rescheduled event for appointmentId: {}", appointment.getAppointmentId());
            
        } catch (Exception e) {
            log.error("Failed to publish appointment rescheduled event for appointmentId: {}", 
                     appointment.getAppointmentId(), e);
        }
    }
}
