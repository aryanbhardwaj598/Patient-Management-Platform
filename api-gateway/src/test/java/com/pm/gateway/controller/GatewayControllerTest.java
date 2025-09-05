package com.pm.gateway.controller;

import com.pm.gateway.service.RateLimitingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(GatewayController.class)
class GatewayControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private RateLimitingService rateLimitingService;

    @Test
    void health_ReturnsOk() {
        webTestClient.get()
                .uri("/api/v1/gateway/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.service").isEqualTo("API Gateway");
    }

    @Test
    void getRateLimitStatus_ReturnsStatus() {
        when(rateLimitingService.getCurrentRequestCount(anyString(), anyString()))
                .thenReturn(Mono.just(5L));

        webTestClient.get()
                .uri("/api/v1/gateway/rate-limit/status?clientIp=127.0.0.1&endpoint=/test")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.clientIp").isEqualTo("127.0.0.1")
                .jsonPath("$.endpoint").isEqualTo("/test")
                .jsonPath("$.currentRequests").isEqualTo(5);
    }

    @Test
    void resetRateLimit_ReturnsSuccess() {
        when(rateLimitingService.resetRateLimit(anyString(), anyString()))
                .thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/api/v1/gateway/rate-limit/reset?clientIp=127.0.0.1&endpoint=/test")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Rate limit reset successfully");
    }

    @Test
    void getServices_ReturnsServicesList() {
        webTestClient.get()
                .uri("/api/v1/gateway/services")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.services").exists()
                .jsonPath("$.services.authentication-service").exists()
                .jsonPath("$.services.patient-service").exists()
                .jsonPath("$.services.doctor-service").exists();
    }
}
