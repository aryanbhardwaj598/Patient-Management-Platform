package com.pm.authservice.security;

import com.pm.authservice.entity.User;
import com.pm.authservice.enums.AccountStatus;
import com.pm.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);
        
        User user = userRepository.findByEmailWithRoles(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
            
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountStatusException("Account is " + user.getStatus().name().toLowerCase());
        }
        
        return CustomUserDetails.builder()
            .userId(user.getId())
            .username(user.getEmail())
            .password(user.getPassword())
            .userType(user.getUserType())
            .authorities(getAuthorities(user))
            .permissions(getPermissions(user))
            .accountNonExpired(true)
            .accountNonLocked(user.getStatus() != AccountStatus.LOCKED)
            .credentialsNonExpired(true)
            .enabled(user.getStatus() == AccountStatus.ACTIVE)
            .build();
    }
    
    private Set<GrantedAuthority> getAuthorities(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        
        user.getRoles().forEach(role -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().name()));
            
            role.getPermissions().forEach(permission -> 
                authorities.add(new SimpleGrantedAuthority(permission.getName().name()))
            );
        });
        
        return authorities;
    }
    
    private Set<String> getPermissions(User user) {
        return user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream())
            .map(permission -> permission.getName().name())
            .collect(Collectors.toSet());
    }
    
    public static class AccountStatusException extends RuntimeException {
        public AccountStatusException(String message) {
            super(message);
        }
    }
}
