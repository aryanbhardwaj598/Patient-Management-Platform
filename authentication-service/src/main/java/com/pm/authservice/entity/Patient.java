package com.pm.authservice.entity;

import com.pm.authservice.enums.UserType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.Random;

@Entity
@Table(name = "patients")
@DiscriminatorValue("PATIENT")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class Patient extends User {
    
    @Column(unique = true)
    private String patientId; // Format: PAT-XXXXX
    
    private LocalDate dateOfBirth;
    private String bloodGroup;
    private String address;
    private String emergencyContact;
    private String medicalHistory;
    
    @PrePersist
    private void generatePatientId() {
        if (patientId == null) {
            patientId = "PAT-" + String.format("%05d", new Random().nextInt(100000));
        }
        setUserType(UserType.PATIENT);
    }
}
