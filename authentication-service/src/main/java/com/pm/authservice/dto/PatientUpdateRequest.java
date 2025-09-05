package com.pm.authservice.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PatientUpdateRequest extends UpdateProfileRequest {
    
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;
    
    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Invalid emergency contact format")
    private String emergencyContact;
}
