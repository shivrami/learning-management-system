
package com.rs.Learnin_Management_System.util;

import io.jsonwebtoken.*;

import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.service.UserService;

import java.security.Key;

import java.util.Date;

@Component

public class JwtUtil {
	
	@Autowired
    private UserService userService;


	private final String SECRET_KEY = "secret_key_12345678901234567890123456789012";
	private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 1 day in milliseconds



    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    /**
     * Generate JWT token with email in subject (maintaining original format)
     */
    public String generateToken(String email, String role, long expirationMillis) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Generate JWT token with user ID in subject (new format)
     */
    public String generateTokenWithUserId(Long userId, String email, String role, long expirationMillis) {
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("email", email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extract username/email from token
     */
    public String extractUsername(String token) {
        Claims claims = getClaims(token);
        
        // Check if email is in claims (new format)
        String email = claims.get("email", String.class);
        if (email != null) {
            return email;
        }
        
        // Otherwise, email is in subject (old format)
        return claims.getSubject();
    }

    /**
     * Extract user ID from token - works with both old and new token formats
     */
    public Long extractUserId(String token) {
        try {
            Claims claims = getClaims(token);
            String subject = claims.getSubject();
            
            // Try to parse as Long first (new token format with user ID in subject)
            try {
                return Long.valueOf(subject);
            } catch (NumberFormatException e) {
                // Subject is email (old token format), get user ID from database
                User user = userService.findByEmail(subject)
                        .orElseThrow(() -> new RuntimeException("User not found for email: " + subject));
                return user.getId();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract user ID from token: " + e.getMessage());
        }
    }

    /**
     * Extract role from token
     */
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * Validate token
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    /**
     * Get all claims from token
     */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}