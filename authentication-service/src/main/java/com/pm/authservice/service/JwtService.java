package com.pm.authservice.service;

import com.pm.authservice.entity.RefreshToken;
import com.pm.authservice.entity.User;
import com.pm.authservice.repository.RefreshTokenRepository;
import com.pm.authservice.security.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {
    
    @Value("${auth.jwt.secret}")
    private String jwtSecret;
    
    @Value("${auth.jwt.access-token.expiration:900000}") // 15 minutes
    private Long accessTokenExpiration;
    
    @Value("${auth.jwt.refresh-token.expiration:604800000}") // 7 days
    private Long refreshTokenExpiration;
    
    private final RedisTemplate<String, String> redisTemplate;
    private final RefreshTokenRepository refreshTokenRepository;
    
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        
        // Add user-specific claims
        if (userDetails instanceof CustomUserDetails customUser) {
            extraClaims.put("userId", customUser.getUserId());
            extraClaims.put("userType", customUser.getUserType());
            extraClaims.put("roles", customUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .collect(Collectors.toList()));
            extraClaims.put("permissions", customUser.getPermissions());
        }
        
        return Jwts.builder()
            .setClaims(extraClaims)
            .setSubject(userDetails.getUsername())
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
            .setId(UUID.randomUUID().toString()) // JTI for blacklisting
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }
    
    public String generateRefreshToken(User user) {
        String refreshToken = Jwts.builder()
            .setSubject(user.getEmail())
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
            .setId(UUID.randomUUID().toString())
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
            
        // Store refresh token in database
        RefreshToken tokenEntity = RefreshToken.builder()
            .token(refreshToken)
            .user(user)
            .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
            .revoked(false)
            .build();
            
        refreshTokenRepository.save(tokenEntity);
        
        // Also store in Redis for fast access
        redisTemplate.opsForValue().set(
            "refresh_token:" + user.getEmail(), 
            refreshToken, 
            java.time.Duration.ofMillis(refreshTokenExpiration)
        );
        
        return refreshToken;
    }
    
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }
    
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
    
    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && 
                !isTokenExpired(token) && 
                !isTokenBlacklisted(token));
    }
    
    public Boolean validateRefreshToken(String refreshToken) {
        try {
            String username = extractUsername(refreshToken);
            
            // Check in database first
            Optional<RefreshToken> tokenEntity = refreshTokenRepository.findByToken(refreshToken);
            if (tokenEntity.isEmpty() || tokenEntity.get().getRevoked() || 
                tokenEntity.get().getExpiryDate().isBefore(LocalDateTime.now())) {
                return false;
            }
            
            // Check in Redis
            String storedToken = redisTemplate.opsForValue().get("refresh_token:" + username);
            return refreshToken.equals(storedToken) && !isTokenExpired(refreshToken);
            
        } catch (Exception e) {
            log.error("Invalid refresh token: {}", e.getMessage());
            return false;
        }
    }
    
    public void blacklistToken(String token) {
        String jti = extractJti(token);
        Date expiration = extractExpiration(token);
        long expirationTime = expiration.getTime() - System.currentTimeMillis();
        
        if (expirationTime > 0) {
            redisTemplate.opsForValue().set(
                "blacklisted_token:" + jti, 
                "true", 
                java.time.Duration.ofMillis(expirationTime)
            );
        }
    }
    
    public boolean isTokenBlacklisted(String token) {
        String jti = extractJti(token);
        return Boolean.TRUE.equals(redisTemplate.hasKey("blacklisted_token:" + jti));
    }
    
    public void revokeRefreshToken(String username) {
        // Revoke in database
        User user = new User();
        user.setEmail(username);
        refreshTokenRepository.revokeAllUserTokens(user);
        
        // Remove from Redis
        redisTemplate.delete("refresh_token:" + username);
    }
    
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.revokeAllUserTokens(user);
        redisTemplate.delete("refresh_token:" + user.getEmail());
    }
}
