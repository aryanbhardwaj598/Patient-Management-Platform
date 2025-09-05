package com.pm.authservice.entity;

import com.pm.authservice.enums.Specialization;
import com.pm.authservice.enums.UserType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Random;

@Entity
@Table(name = "doctors")
@DiscriminatorValue("DOCTOR")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class Doctor extends User {
    
    @Column(unique = true)
    private String doctorId; // Format: DOC-XXXXX
    
    @Column(unique = true, nullable = false)
    private String medicalLicenseNumber;
    
    @Enumerated(EnumType.STRING)
    private Specialization specialization;
    
    private String qualifications;
    private Integer experienceYears;
    private String hospitalAffiliation;
    private BigDecimal consultationFee;
    
    @PrePersist
    private void generateDoctorId() {
        if (doctorId == null) {
            doctorId = "DOC-" + String.format("%05d", new Random().nextInt(100000));
        }
        setUserType(UserType.DOCTOR);
    }
}
