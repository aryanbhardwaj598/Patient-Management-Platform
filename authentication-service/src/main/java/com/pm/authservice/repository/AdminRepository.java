package com.pm.authservice.repository;

import com.pm.authservice.entity.Admin;
import com.pm.authservice.enums.AdminLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    
    Optional<Admin> findByAdminId(String adminId);
    
    Optional<Admin> findByEmail(String email);
    
    boolean existsByAdminId(String adminId);
    
    List<Admin> findByLevel(AdminLevel level);
    
    List<Admin> findByDepartment(String department);
}
