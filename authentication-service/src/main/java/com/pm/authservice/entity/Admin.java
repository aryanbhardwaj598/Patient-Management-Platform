package com.pm.authservice.entity;

import com.pm.authservice.enums.AdminLevel;
import com.pm.authservice.enums.UserType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Random;

@Entity
@Table(name = "admins")
@DiscriminatorValue("ADMIN")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
public class Admin extends User {
    
    @Column(unique = true)
    private String adminId; // Format: ADM-XXXXX
    
    private String department;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AdminLevel level = AdminLevel.STANDARD;
    
    @PrePersist
    private void generateAdminId() {
        if (adminId == null) {
            adminId = "ADM-" + String.format("%05d", new Random().nextInt(100000));
        }
        setUserType(UserType.ADMIN);
    }
}
