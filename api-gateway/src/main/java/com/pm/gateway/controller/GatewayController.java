package com.pm.gateway.controller;

import com.pm.gateway.service.RateLimitingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/gateway")
@RequiredArgsConstructor
public class GatewayController {

    private final RateLimitingService rateLimitingService;

    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, Object>>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "API Gateway");
        response.put("timestamp", java.time.Instant.now().toString());
        
        return Mono.just(ResponseEntity.ok(response));
    }

    @GetMapping("/rate-limit/status")
    public Mono<ResponseEntity<Map<String, Object>>> getRateLimitStatus(
            @RequestParam String clientIp,
            @RequestParam String endpoint) {
        
        return rateLimitingService.getCurrentRequestCount(clientIp, endpoint)
                .map(count -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("clientIp", clientIp);
                    response.put("endpoint", endpoint);
                    response.put("currentRequests", count);
                    response.put("limit", 100); // Default limit
                    response.put("timestamp", java.time.Instant.now().toString());
                    
                    return ResponseEntity.ok(response);
                });
    }

    @PostMapping("/rate-limit/reset")
    public Mono<ResponseEntity<Map<String, Object>>> resetRateLimit(
            @RequestParam String clientIp,
            @RequestParam String endpoint) {
        
        return rateLimitingService.resetRateLimit(clientIp, endpoint)
                .then(Mono.just(ResponseEntity.ok(Map.of(
                        "message", "Rate limit reset successfully",
                        "clientIp", clientIp,
                        "endpoint", endpoint,
                        "timestamp", java.time.Instant.now().toString()
                ))));
    }

    @GetMapping("/services")
    public Mono<ResponseEntity<Map<String, Object>>> getServices() {
        Map<String, Object> services = new HashMap<>();
        services.put("authentication-service", Map.of(
                "url", "http://localhost:8084",
                "status", "UP",
                "endpoints", "/api/v1/auth/**"
        ));
        services.put("patient-service", Map.of(
                "url", "http://localhost:8081",
                "status", "UP",
                "endpoints", "/api/v1/patients/**"
        ));
        services.put("doctor-service", Map.of(
                "url", "http://localhost:8082",
                "status", "UP",
                "endpoints", "/api/v1/doctors/**"
        ));
        services.put("appointment-service", Map.of(
                "url", "http://localhost:8083",
                "status", "UP",
                "endpoints", "/api/v1/appointments/**"
        ));
        services.put("billing-service", Map.of(
                "url", "http://localhost:8085",
                "status", "UP",
                "endpoints", "/api/v1/billing/**"
        ));
        services.put("notification-service", Map.of(
                "url", "http://localhost:8086",
                "status", "UP",
                "endpoints", "/api/v1/notifications/**"
        ));

        Map<String, Object> response = new HashMap<>();
        response.put("services", services);
        response.put("timestamp", java.time.Instant.now().toString());
        
        return Mono.just(ResponseEntity.ok(response));
    }
}
