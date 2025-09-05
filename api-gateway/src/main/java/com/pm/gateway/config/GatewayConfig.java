package com.pm.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Authentication Service Routes
                .route("auth-service", r -> r
                        .path("/api/v1/auth/**")
                        .uri("http://localhost:8084")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("auth-service-cb")
                                        .setFallbackUri("forward:/fallback/auth"))
                        )
                )
                
                // Patient Service Routes
                .route("patient-service", r -> r
                        .path("/api/v1/patients/**")
                        .uri("http://localhost:8081")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("patient-service-cb")
                                        .setFallbackUri("forward:/fallback/patient"))
                        )
                )
                
                // Doctor Service Routes
                .route("doctor-service", r -> r
                        .path("/api/v1/doctors/**")
                        .uri("http://localhost:8082")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("doctor-service-cb")
                                        .setFallbackUri("forward:/fallback/doctor"))
                        )
                )
                
                // Appointment Service Routes
                .route("appointment-service", r -> r
                        .path("/api/v1/appointments/**")
                        .uri("http://localhost:8083")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("appointment-service-cb")
                                        .setFallbackUri("forward:/fallback/appointment"))
                        )
                )
                
                // Billing Service Routes
                .route("billing-service", r -> r
                        .path("/api/v1/billing/**")
                        .uri("http://localhost:8085")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("billing-service-cb")
                                        .setFallbackUri("forward:/fallback/billing"))
                        )
                )
                
                // Notification Service Routes
                .route("notification-service", r -> r
                        .path("/api/v1/notifications/**")
                        .uri("http://localhost:8086")
                        .filters(f -> f
                                .stripPrefix(0)
                                .circuitBreaker(config -> config
                                        .setName("notification-service-cb")
                                        .setFallbackUri("forward:/fallback/notification"))
                        )
                )
                
                // Health Check Routes (Public)
                .route("health-checks", r -> r
                        .path("/actuator/health/**")
                        .uri("http://localhost:8084")
                        .filters(f -> f.stripPrefix(1))
                )
                
                // Swagger Documentation Routes
                .route("swagger-ui", r -> r
                        .path("/swagger-ui/**", "/v3/api-docs/**")
                        .uri("http://localhost:8084")
                        .filters(f -> f.stripPrefix(0))
                )
                
                .build();
    }
}
