package com.pm.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${auth.email.from-address:noreply@hospital.com}")
    private String fromAddress;
    
    public void sendVerificationEmail(String to, String token) {
        log.info("Sending verification email to: {}", to);
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("Email Verification - Patient Management System");
        message.setText(buildVerificationEmailBody(token));
        
        try {
            mailSender.send(message);
            log.info("Verification email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", to, e);
            throw new EmailSendingException("Failed to send verification email", e);
        }
    }
    
    public void sendPasswordResetEmail(String to, String token) {
        log.info("Sending password reset email to: {}", to);
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("Password Reset - Patient Management System");
        message.setText(buildPasswordResetEmailBody(token));
        
        try {
            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
            throw new EmailSendingException("Failed to send password reset email", e);
        }
    }
    
    public void sendWelcomeEmail(String to, String firstName) {
        log.info("Sending welcome email to: {}", to);
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("Welcome to Patient Management System");
        message.setText(buildWelcomeEmailBody(firstName));
        
        try {
            mailSender.send(message);
            log.info("Welcome email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", to, e);
            throw new EmailSendingException("Failed to send welcome email", e);
        }
    }
    
    private String buildVerificationEmailBody(String token) {
        return String.format("""
            Dear User,
            
            Thank you for registering with our Patient Management System.
            
            Please click the link below to verify your email address:
            %s/verify-email?token=%s
            
            This link will expire in 24 hours.
            
            If you did not create an account, please ignore this email.
            
            Best regards,
            Patient Management System Team
            """, getBaseUrl(), token);
    }
    
    private String buildPasswordResetEmailBody(String token) {
        return String.format("""
            Dear User,
            
            You have requested to reset your password for the Patient Management System.
            
            Please click the link below to reset your password:
            %s/reset-password?token=%s
            
            This link will expire in 1 hour.
            
            If you did not request this password reset, please ignore this email.
            
            Best regards,
            Patient Management System Team
            """, getBaseUrl(), token);
    }
    
    private String buildWelcomeEmailBody(String firstName) {
        return String.format("""
            Dear %s,
            
            Welcome to the Patient Management System!
            
            Your account has been successfully created and verified.
            
            You can now:
            - Book appointments with doctors
            - View your medical history
            - Manage your profile
            - Access all available services
            
            If you have any questions, please contact our support team.
            
            Best regards,
            Patient Management System Team
            """, firstName);
    }
    
    private String getBaseUrl() {
        // This should be configured based on your environment
        return "http://localhost:8080/auth-service";
    }
    
    public static class EmailSendingException extends RuntimeException {
        public EmailSendingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
