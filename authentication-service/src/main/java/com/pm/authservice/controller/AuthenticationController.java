package com.pm.authservice.controller;

import com.pm.authservice.dto.*;
import com.pm.authservice.security.CustomUserDetails;
import com.pm.authservice.security.CustomUserDetailsService;
import com.pm.authservice.service.AuthenticationService;
import com.pm.authservice.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication Management", description = "APIs for user authentication and authorization")
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    
    @PostMapping("/register/patient")
    @Operation(summary = "Register a new patient", 
               description = "Create a new patient account with basic information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Patient registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "409", description = "User already exists")
    })
    public ResponseEntity<AuthResponse> registerPatient(
            @Parameter(description = "Patient registration request", required = true)
            @Valid @RequestBody PatientRegistrationRequest request) {
        
        log.info("Registering new patient with email: {}", request.getEmail());
        
        AuthResponse response = authenticationService.registerPatient(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/register/doctor")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Register a new doctor", 
               description = "Create a new doctor account (Admin only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Doctor registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "409", description = "User already exists")
    })
    public ResponseEntity<AuthResponse> registerDoctor(
            @Parameter(description = "Doctor registration request", required = true)
            @Valid @RequestBody DoctorRegistrationRequest request) {
        
        log.info("Registering new doctor with email: {}", request.getEmail());
        
        AuthResponse response = authenticationService.registerDoctor(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/register/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Register a new admin", 
               description = "Create a new admin account (Super Admin only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Admin registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "409", description = "User already exists")
    })
    public ResponseEntity<AuthResponse> registerAdmin(
            @Parameter(description = "Admin registration request", required = true)
            @Valid @RequestBody AdminRegistrationRequest request) {
        
        log.info("Registering new admin with email: {}", request.getEmail());
        
        AuthResponse response = authenticationService.registerAdmin(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/login")
    @Operation(summary = "User login", 
               description = "Authenticate user and return JWT tokens")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login successful"),
        @ApiResponse(responseCode = "400", description = "Invalid credentials"),
        @ApiResponse(responseCode = "401", description = "Authentication failed")
    })
    public ResponseEntity<AuthResponse> login(
            @Parameter(description = "Login request", required = true)
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Login attempt for email: {}", request.getEmail());
        
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(
            authenticationService.getUserById(userDetails.getUserId()));
        
        // Log successful login
        authenticationService.recordSuccessfulLogin(userDetails.getUserId(), 
            getClientIpAddress(httpRequest));
        
        AuthResponse response = AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(900L) // 15 minutes
            .user(UserDto.from(userDetails))
            .build();
            
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", 
               description = "Generate new access token using refresh token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid refresh token")
    })
    public ResponseEntity<TokenRefreshResponse> refreshToken(
            @Parameter(description = "Token refresh request", required = true)
            @Valid @RequestBody TokenRefreshRequest request) {
        
        log.info("Token refresh request");
        
        String refreshToken = request.getRefreshToken();
        
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw new TokenRefreshException("Invalid refresh token");
        }
        
        String username = jwtService.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String newAccessToken = jwtService.generateAccessToken(userDetails);
        
        TokenRefreshResponse response = TokenRefreshResponse.builder()
            .accessToken(newAccessToken)
            .tokenType("Bearer")
            .expiresIn(900L)
            .build();
            
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "User logout", 
               description = "Logout user and invalidate tokens")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logout successful"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<MessageResponse> logout(
            HttpServletRequest request,
            Authentication authentication) {
        
        log.info("Logout request for user: {}", authentication.getName());
        
        String token = extractTokenFromRequest(request);
        if (token != null) {
            jwtService.blacklistToken(token);
            jwtService.revokeRefreshToken(authentication.getName());
        }
        
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
    
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Change password", 
               description = "Change user password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Password changed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<MessageResponse> changePassword(
            @Parameter(description = "Change password request", required = true)
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        
        log.info("Password change request for user: {}", authentication.getName());
        
        authenticationService.changePassword(authentication.getName(), request);
        
        return ResponseEntity.ok(new MessageResponse("Password changed successfully"));
    }
    
    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", 
               description = "Initiate password reset process")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Password reset instructions sent"),
        @ApiResponse(responseCode = "400", description = "Invalid email")
    })
    public ResponseEntity<MessageResponse> forgotPassword(
            @Parameter(description = "Forgot password request", required = true)
            @Valid @RequestBody ForgotPasswordRequest request) {
        
        log.info("Forgot password request for email: {}", request.getEmail());
        
        authenticationService.initiateForgotPassword(request.getEmail());
        
        return ResponseEntity.ok(new MessageResponse("Password reset instructions sent to email"));
    }
    
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", 
               description = "Reset password using reset token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Password reset successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid token or request data")
    })
    public ResponseEntity<MessageResponse> resetPassword(
            @Parameter(description = "Reset password request", required = true)
            @Valid @RequestBody ResetPasswordRequest request) {
        
        log.info("Password reset request");
        
        authenticationService.resetPassword(request);
        
        return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
    }
    
    @PostMapping("/verify-email")
    @Operation(summary = "Verify email", 
               description = "Verify user email address")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Email verified successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid verification token")
    })
    public ResponseEntity<MessageResponse> verifyEmail(
            @Parameter(description = "Email verification request", required = true)
            @Valid @RequestBody EmailVerificationRequest request) {
        
        log.info("Email verification request");
        
        authenticationService.verifyEmail(request.getToken());
        
        return ResponseEntity.ok(new MessageResponse("Email verified successfully"));
    }
    
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user profile", 
               description = "Get current user profile information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<UserProfileResponse> getProfile(Authentication authentication) {
        
        log.info("Profile request for user: {}", authentication.getName());
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UserProfileResponse profile = authenticationService.getUserProfile(userDetails.getUserId());
        
        return ResponseEntity.ok(profile);
    }
    
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update user profile", 
               description = "Update current user profile information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<UserProfileResponse> updateProfile(
            @Parameter(description = "Update profile request", required = true)
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        
        log.info("Profile update request for user: {}", authentication.getName());
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UserProfileResponse profile = authenticationService.updateUserProfile(userDetails.getUserId(), request);
        
        return ResponseEntity.ok(profile);
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
    
    public static class TokenRefreshException extends RuntimeException {
        public TokenRefreshException(String message) {
            super(message);
        }
    }
}
