package com.pm.authservice.dto;

import com.pm.authservice.entity.Admin;
import com.pm.authservice.entity.Doctor;
import com.pm.authservice.entity.Patient;
import com.pm.authservice.entity.User;
import com.pm.authservice.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private UserType userType;
    private Set<String> roles;
    private Set<String> permissions;
    private Boolean emailVerified;
    private Boolean twoFactorEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    
    // Type-specific fields
    private String patientId;
    private String doctorId;
    private String adminId;
    private LocalDate dateOfBirth;
    private String bloodGroup;
    private String address;
    private String emergencyContact;
    private String medicalLicenseNumber;
    private String specialization;
    private String qualifications;
    private Integer experienceYears;
    private String hospitalAffiliation;
    private BigDecimal consultationFee;
    private String department;
    private String adminLevel;
    
    public static UserProfileResponse from(User user) {
        UserProfileResponse.UserProfileResponseBuilder builder = UserProfileResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .userType(user.getUserType())
            .emailVerified(user.getEmailVerified())
            .twoFactorEnabled(user.getTwoFactorEnabled())
            .createdAt(user.getCreatedAt())
            .lastLoginAt(user.getLastLoginAt())
            .roles(user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet()))
            .permissions(user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName().name())
                .collect(Collectors.toSet()));
        
        // Add type-specific fields
        if (user instanceof Patient patient) {
            builder.patientId(patient.getPatientId())
                   .dateOfBirth(patient.getDateOfBirth())
                   .bloodGroup(patient.getBloodGroup())
                   .address(patient.getAddress())
                   .emergencyContact(patient.getEmergencyContact());
        } else if (user instanceof Doctor doctor) {
            builder.doctorId(doctor.getDoctorId())
                   .medicalLicenseNumber(doctor.getMedicalLicenseNumber())
                   .specialization(doctor.getSpecialization() != null ? doctor.getSpecialization().name() : null)
                   .qualifications(doctor.getQualifications())
                   .experienceYears(doctor.getExperienceYears())
                   .hospitalAffiliation(doctor.getHospitalAffiliation())
                   .consultationFee(doctor.getConsultationFee());
        } else if (user instanceof Admin admin) {
            builder.adminId(admin.getAdminId())
                   .department(admin.getDepartment())
                   .adminLevel(admin.getLevel() != null ? admin.getLevel().name() : null);
        }
        
        return builder.build();
    }
}
