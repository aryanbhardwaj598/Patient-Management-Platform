package com.pm.appointmentservice.exception;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(String message) {
        super(message);
    }
    
    public PatientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
