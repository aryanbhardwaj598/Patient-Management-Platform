package com.pm.authservice.repository;

import com.pm.authservice.entity.Permission;
import com.pm.authservice.enums.PermissionName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    Optional<Permission> findByName(PermissionName name);
    
    boolean existsByName(PermissionName name);
}
