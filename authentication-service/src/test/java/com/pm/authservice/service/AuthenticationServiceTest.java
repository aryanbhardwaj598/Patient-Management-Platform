package com.pm.authservice.service;

import com.pm.authservice.dto.PatientRegistrationRequest;
import com.pm.authservice.entity.Patient;
import com.pm.authservice.entity.Role;
import com.pm.authservice.enums.RoleName;
import com.pm.authservice.repository.PatientRepository;
import com.pm.authservice.repository.RoleRepository;
import com.pm.authservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthenticationService authenticationService;

    private PatientRegistrationRequest registrationRequest;
    private Role patientRole;
    private Patient patient;

    @BeforeEach
    void setUp() {
        registrationRequest = PatientRegistrationRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .address("123 Main St")
                .build();

        patientRole = Role.builder()
                .id(1L)
                .name(RoleName.PATIENT)
                .description("Patient role")
                .build();

        patient = Patient.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("+1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .address("123 Main St")
                .build();
    }

    @Test
    void registerPatient_Success() {
        // Given
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.PATIENT)).thenReturn(Optional.of(patientRole));
        when(passwordEncoder.encode("Password123!")).thenReturn("encodedPassword");
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);

        // When
        var response = authenticationService.registerPatient(registrationRequest);

        // Then
        assertNotNull(response);
        assertEquals("test@example.com", response.getUser().getEmail());
        assertEquals("John", response.getUser().getFirstName());
        assertEquals("Doe", response.getUser().getLastName());

        verify(userRepository).existsByEmail("test@example.com");
        verify(roleRepository).findByName(RoleName.PATIENT);
        verify(passwordEncoder).encode("Password123!");
        verify(patientRepository).save(any(Patient.class));
        verify(emailService).sendVerificationEmail(anyString(), anyString());
    }

    @Test
    void registerPatient_UserAlreadyExists() {
        // Given
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        assertThrows(AuthenticationService.UserAlreadyExistsException.class, () -> {
            authenticationService.registerPatient(registrationRequest);
        });

        verify(userRepository).existsByEmail("test@example.com");
        verify(roleRepository, never()).findByName(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void registerPatient_RoleNotFound() {
        // Given
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.PATIENT)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AuthenticationService.RoleNotFoundException.class, () -> {
            authenticationService.registerPatient(registrationRequest);
        });

        verify(userRepository).existsByEmail("test@example.com");
        verify(roleRepository).findByName(RoleName.PATIENT);
        verify(patientRepository, never()).save(any());
    }
}
