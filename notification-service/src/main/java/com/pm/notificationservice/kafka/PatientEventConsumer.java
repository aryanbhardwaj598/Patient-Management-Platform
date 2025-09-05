package com.pm.notificationservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import com.pm.notificationservice.email.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service // Marks this as a Spring-managed service
@RequiredArgsConstructor // Auto-generates constructor for final fields (emailService)
@Slf4j // Lombok annotation to auto-create a logger (log.info, log.error)
public class PatientEventConsumer {

    private final EmailService emailService;

    /**
     * Listens to the "patient" Kafka topic and handles patient-created events.
     * The Kafka message value is consumed directly as byte[].
     */
    @KafkaListener(topics = "patient", groupId = "notification-service")
    public void consume(byte[] eventBytes) {
        try {
            // Deserialize Protobuf message
            PatientEvent event = PatientEvent.parseFrom(eventBytes);

            // Only process if event type is 'PATIENT_CREATED'
            if ("PATIENT_CREATED".equalsIgnoreCase(event.getEventType())) {
                log.info("📥 New patient registered: Name={}, Email={}", event.getName(), event.getEmail());

                // Trigger email notification
                emailService.sendWelcomeEmail(event);
            } else {
                log.info("🔄 Ignored event type: {}", event.getEventType());
            }

        } catch (InvalidProtocolBufferException e) {
            log.error("❌ Failed to parse Kafka event (invalid protobuf): {}", e.getMessage());
        } catch (Exception e) {
            log.error("❌ Unexpected error while handling patient event: {}", e.getMessage());
        }
    }
}
