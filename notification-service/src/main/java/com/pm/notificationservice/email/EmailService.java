package com.pm.notificationservice.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    // Spring Boot automatically configures this using your mail settings


    private final JavaMailSender mailSender;

    /**
     * Sends a basic welcome email to the newly registered patient.
     * @param event - contains patient name and email from Kafka
     */
    public void sendWelcomeEmail(PatientEvent event) {
        try {
            // Create a simple text email
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(event.getEmail());
            message.setSubject("Welcome to Our Healthcare Platform");
            message.setText("Dear " + event.getName() + ",\n\n"
                    + "Thank you for registering with us. We're excited to help manage your care journey!\n\n"
                    + "Best regards,\n"
                    + "Your Healthcare Team");

            // Send the email
            mailSender.send(message);

            log.info("📧 Welcome email sent to {}", event.getEmail());
        } catch (Exception e) {
            log.error("❌ Failed to send welcome email to {}: {}", event.getEmail(), e.getMessage());
        }
    }
}
