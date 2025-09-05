package com.pm.authservice.dto;

import com.pm.authservice.entity.Admin;
import com.pm.authservice.entity.Doctor;
import com.pm.authservice.entity.Patient;
import com.pm.authservice.entity.User;
import com.pm.authservice.enums.UserType;
import com.pm.authservice.security.CustomUserDetails;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private UserType userType;
    private Set<String> roles;
    private Set<String> permissions;
    private Boolean emailVerified;
    private Boolean twoFactorEnabled;
    
    // Type-specific fields
    private String patientId;
    private String doctorId;
    private String adminId;
    private String medicalLicenseNumber;
    private String department;
    
    public static UserDto from(CustomUserDetails userDetails) {
        return UserDto.builder()
            .id(userDetails.getUserId())
            .email(userDetails.getUsername())
            .userType(userDetails.getUserType())
            .roles(userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(auth -> auth.substring(5))
                .collect(Collectors.toSet()))
            .permissions(userDetails.getPermissions())
            .build();
    }
    
    public static UserDto from(User user) {
        UserDto.UserDtoBuilder builder = UserDto.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .userType(user.getUserType())
            .emailVerified(user.getEmailVerified())
            .twoFactorEnabled(user.getTwoFactorEnabled())
            .roles(user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet()))
            .permissions(user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName().name())
                .collect(Collectors.toSet()));
        
        // Add type-specific fields
        if (user instanceof Patient patient) {
            builder.patientId(patient.getPatientId());
        } else if (user instanceof Doctor doctor) {
            builder.doctorId(doctor.getDoctorId())
                   .medicalLicenseNumber(doctor.getMedicalLicenseNumber());
        } else if (user instanceof Admin admin) {
            builder.adminId(admin.getAdminId())
                   .department(admin.getDepartment());
        }
        
        return builder.build();
    }
}
