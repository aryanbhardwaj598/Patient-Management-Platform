package com.pm.authservice.repository;

import com.pm.authservice.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    Optional<Patient> findByPatientId(String patientId);
    
    Optional<Patient> findByEmail(String email);
    
    boolean existsByPatientId(String patientId);
}
