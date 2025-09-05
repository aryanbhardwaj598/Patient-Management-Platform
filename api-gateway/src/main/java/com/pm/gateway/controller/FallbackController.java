package com.pm.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public Mono<ResponseEntity<Map<String, Object>>> authServiceFallback() {
        return Mono.just(createFallbackResponse("Authentication Service", "Service temporarily unavailable"));
    }

    @GetMapping("/patient")
    public Mono<ResponseEntity<Map<String, Object>>> patientServiceFallback() {
        return Mono.just(createFallbackResponse("Patient Service", "Service temporarily unavailable"));
    }

    @GetMapping("/doctor")
    public Mono<ResponseEntity<Map<String, Object>>> doctorServiceFallback() {
        return Mono.just(createFallbackResponse("Doctor Service", "Service temporarily unavailable"));
    }

    @GetMapping("/appointment")
    public Mono<ResponseEntity<Map<String, Object>>> appointmentServiceFallback() {
        return Mono.just(createFallbackResponse("Appointment Service", "Service temporarily unavailable"));
    }

    @GetMapping("/billing")
    public Mono<ResponseEntity<Map<String, Object>>> billingServiceFallback() {
        return Mono.just(createFallbackResponse("Billing Service", "Service temporarily unavailable"));
    }

    @GetMapping("/notification")
    public Mono<ResponseEntity<Map<String, Object>>> notificationServiceFallback() {
        return Mono.just(createFallbackResponse("Notification Service", "Service temporarily unavailable"));
    }

    private ResponseEntity<Map<String, Object>> createFallbackResponse(String serviceName, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("error", "Service Unavailable");
        response.put("service", serviceName);
        response.put("message", message);
        response.put("retryAfter", 30); // Retry after 30 seconds

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
