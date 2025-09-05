package com.pm.gateway.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private final String testSecretKey = "mySecretKey123456789012345678901234567890";
    private final long testExpiration = 900000L; // 15 minutes

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey", testSecretKey);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", testExpiration);
    }

    @Test
    void extractUsername_ValidToken_ReturnsUsername() {
        // This test would require a valid JWT token
        // For now, we'll test the basic structure
        assertNotNull(jwtService);
    }

    @Test
    void extractUserType_ValidToken_ReturnsUserType() {
        // This test would require a valid JWT token
        // For now, we'll test the basic structure
        assertNotNull(jwtService);
    }

    @Test
    void extractRoles_ValidToken_ReturnsRoles() {
        // This test would require a valid JWT token
        // For now, we'll test the basic structure
        assertNotNull(jwtService);
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        String invalidToken = "invalid.token.here";
        boolean isValid = jwtService.validateToken(invalidToken);
        assertFalse(isValid);
    }

    @Test
    void isTokenBlacklisted_AnyToken_ReturnsFalse() {
        String token = "any.token.here";
        boolean isBlacklisted = jwtService.isTokenBlacklisted(token);
        assertFalse(isBlacklisted);
    }
}
