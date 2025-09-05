package com.pm.authservice.repository;

import com.pm.authservice.entity.Doctor;
import com.pm.authservice.enums.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    
    Optional<Doctor> findByDoctorId(String doctorId);
    
    Optional<Doctor> findByEmail(String email);
    
    Optional<Doctor> findByMedicalLicenseNumber(String medicalLicenseNumber);
    
    boolean existsByDoctorId(String doctorId);
    
    boolean existsByMedicalLicenseNumber(String medicalLicenseNumber);
    
    List<Doctor> findBySpecialization(Specialization specialization);
}
