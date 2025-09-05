package com.pm.authservice.service;

import com.pm.authservice.dto.*;
import com.pm.authservice.entity.*;
import com.pm.authservice.enums.*;
import com.pm.authservice.repository.*;
import com.pm.authservice.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    
    public AuthResponse registerPatient(PatientRegistrationRequest request) {
        log.info("Registering new patient with email: {}", request.getEmail());
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }
        
        // Create patient entity
        Patient patient = Patient.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .dateOfBirth(request.getDateOfBirth())
                .bloodGroup(request.getBloodGroup())
                .address(request.getAddress())
                .emergencyContact(request.getEmergencyContact())
                .build();
        
        // Assign patient role
        Role patientRole = roleRepository.findByName(RoleName.PATIENT)
                .orElseThrow(() -> new RoleNotFoundException("Patient role not found"));
        patient.getRoles().add(patientRole);
        
        patient = patientRepository.save(patient);
        
        // Generate tokens
        CustomUserDetails userDetails = createUserDetails(patient);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(patient);
        
        // Send verification email
        emailService.sendVerificationEmail(patient.getEmail(), generateVerificationToken(patient));
        
        log.info("Patient registered successfully with ID: {}", patient.getId());
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(900L) // 15 minutes
                .user(UserDto.from(patient))
                .build();
    }
    
    public AuthResponse registerDoctor(DoctorRegistrationRequest request) {
        log.info("Registering new doctor with email: {}", request.getEmail());
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }
        
        if (doctorRepository.existsByMedicalLicenseNumber(request.getMedicalLicenseNumber())) {
            throw new UserAlreadyExistsException("Doctor with license number " + request.getMedicalLicenseNumber() + " already exists");
        }
        
        // Create doctor entity
        Doctor doctor = Doctor.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .medicalLicenseNumber(request.getMedicalLicenseNumber())
                .specialization(request.getSpecialization())
                .qualifications(request.getQualifications())
                .experienceYears(request.getExperienceYears())
                .hospitalAffiliation(request.getHospitalAffiliation())
                .consultationFee(request.getConsultationFee() != null ? request.getConsultationFee() : BigDecimal.ZERO)
                .build();
        
        // Assign doctor role
        Role doctorRole = roleRepository.findByName(RoleName.DOCTOR)
                .orElseThrow(() -> new RoleNotFoundException("Doctor role not found"));
        doctor.getRoles().add(doctorRole);
        
        doctor = doctorRepository.save(doctor);
        
        // Generate tokens
        CustomUserDetails userDetails = createUserDetails(doctor);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(doctor);
        
        // Send verification email
        emailService.sendVerificationEmail(doctor.getEmail(), generateVerificationToken(doctor));
        
        log.info("Doctor registered successfully with ID: {}", doctor.getId());
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(900L)
                .user(UserDto.from(doctor))
                .build();
    }
    
    public AuthResponse registerAdmin(AdminRegistrationRequest request) {
        log.info("Registering new admin with email: {}", request.getEmail());
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }
        
        // Create admin entity
        Admin admin = Admin.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .level(request.getLevel() != null ? request.getLevel() : AdminLevel.STANDARD)
                .build();
        
        // Assign admin role
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new RoleNotFoundException("Admin role not found"));
        admin.getRoles().add(adminRole);
        
        admin = adminRepository.save(admin);
        
        // Generate tokens
        CustomUserDetails userDetails = createUserDetails(admin);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(admin);
        
        // Send verification email
        emailService.sendVerificationEmail(admin.getEmail(), generateVerificationToken(admin));
        
        log.info("Admin registered successfully with ID: {}", admin.getId());
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(900L)
                .user(UserDto.from(admin))
                .build();
    }
    
    public void changePassword(String email, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Revoke all existing tokens
        jwtService.revokeAllUserTokens(user);
        
        log.info("Password changed successfully for user: {}", email);
    }
    
    public void initiateForgotPassword(String email) {
        log.info("Initiating forgot password for user: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        
        String resetToken = generatePasswordResetToken(user);
        emailService.sendPasswordResetEmail(email, resetToken);
        
        log.info("Password reset email sent to: {}", email);
    }
    
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Resetting password with token");
        
        // Validate reset token (implementation depends on your token storage strategy)
        User user = validatePasswordResetToken(request.getToken());
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Revoke all existing tokens
        jwtService.revokeAllUserTokens(user);
        
        log.info("Password reset successfully for user: {}", user.getEmail());
    }
    
    public void verifyEmail(String token) {
        log.info("Verifying email with token");
        
        // Validate verification token (implementation depends on your token storage strategy)
        User user = validateEmailVerificationToken(token);
        
        user.setEmailVerified(true);
        userRepository.save(user);
        
        log.info("Email verified successfully for user: {}", user.getEmail());
    }
    
    public UserProfileResponse getUserProfile(Long userId) {
        log.info("Getting user profile for ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        
        return UserProfileResponse.from(user);
    }
    
    public UserProfileResponse updateUserProfile(Long userId, UpdateProfileRequest request) {
        log.info("Updating user profile for ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        
        // Update basic fields
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        
        // Update type-specific fields
        if (user instanceof Patient patient && request instanceof PatientUpdateRequest patientRequest) {
            if (patientRequest.getAddress() != null) patient.setAddress(patientRequest.getAddress());
            if (patientRequest.getEmergencyContact() != null) patient.setEmergencyContact(patientRequest.getEmergencyContact());
        } else if (user instanceof Doctor doctor && request instanceof DoctorUpdateRequest doctorRequest) {
            if (doctorRequest.getHospitalAffiliation() != null) doctor.setHospitalAffiliation(doctorRequest.getHospitalAffiliation());
            if (doctorRequest.getConsultationFee() != null) doctor.setConsultationFee(doctorRequest.getConsultationFee());
        }
        
        user = userRepository.save(user);
        
        log.info("User profile updated successfully for ID: {}", userId);
        
        return UserProfileResponse.from(user);
    }
    
    public void recordSuccessfulLogin(Long userId, String ipAddress) {
        log.info("Recording successful login for user ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }
    
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
    }
    
    private CustomUserDetails createUserDetails(User user) {
        return CustomUserDetails.builder()
                .userId(user.getId())
                .username(user.getEmail())
                .password(user.getPassword())
                .userType(user.getUserType())
                .authorities(getAuthorities(user))
                .permissions(getPermissions(user))
                .accountNonExpired(true)
                .accountNonLocked(user.getStatus() != AccountStatus.LOCKED)
                .credentialsNonExpired(true)
                .enabled(user.getStatus() == AccountStatus.ACTIVE)
                .build();
    }
    
    private Set<org.springframework.security.core.GrantedAuthority> getAuthorities(User user) {
        Set<org.springframework.security.core.GrantedAuthority> authorities = new HashSet<>();
        
        user.getRoles().forEach(role -> {
            authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role.getName().name()));
            
            role.getPermissions().forEach(permission -> 
                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority(permission.getName().name()))
            );
        });
        
        return authorities;
    }
    
    private Set<String> getPermissions(User user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName().name())
                .collect(java.util.stream.Collectors.toSet());
    }
    
    private String generateVerificationToken(User user) {
        // Implementation for email verification token generation
        return "verification_token_" + user.getId() + "_" + System.currentTimeMillis();
    }
    
    private String generatePasswordResetToken(User user) {
        // Implementation for password reset token generation
        return "reset_token_" + user.getId() + "_" + System.currentTimeMillis();
    }
    
    private User validateEmailVerificationToken(String token) {
        // Implementation for email verification token validation
        // This is a simplified implementation - in production, you'd store tokens in database
        throw new UnsupportedOperationException("Email verification token validation not implemented");
    }
    
    private User validatePasswordResetToken(String token) {
        // Implementation for password reset token validation
        // This is a simplified implementation - in production, you'd store tokens in database
        throw new UnsupportedOperationException("Password reset token validation not implemented");
    }
    
    // Exception classes
    public static class UserAlreadyExistsException extends RuntimeException {
        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }
    
    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
    
    public static class RoleNotFoundException extends RuntimeException {
        public RoleNotFoundException(String message) {
            super(message);
        }
    }
    
    public static class InvalidPasswordException extends RuntimeException {
        public InvalidPasswordException(String message) {
            super(message);
        }
    }
}
