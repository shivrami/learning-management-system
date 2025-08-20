package com.rs.Learnin_Management_System.controller;

import com.rs.Learnin_Management_System.DTO.JwtResponse;
import com.rs.Learnin_Management_System.DTO.LoginRequest;
import com.rs.Learnin_Management_System.DTO.RegisterRequest;
import com.rs.Learnin_Management_System.entity.Status;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.service.UserService;
import com.rs.Learnin_Management_System.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    private static final String UPLOAD_DIR = "uploads/";

    // ✅ Register New User
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userService.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already in use");
        }

        User user = new User();
        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        user.setStatus(Status.Active);

        userService.saveUser(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect credentials");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        User user = userService.findByEmail(request.getEmail()).orElseThrow();

        // Generate tokens with user ID in subject for consistency
        String accessToken = jwtUtil.generateTokenWithUserId(
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(), 
            24 * 60 * 60 * 1000  // 1  minutes
        );
        
        String refreshToken = jwtUtil.generateTokenWithUserId(
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(), 
            7 * 24 * 60 * 60 * 1000L  // 7 days
        );

        JwtResponse response = new JwtResponse();
        response.setToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setFullname(user.getFullname());
        response.setRole(user.getRole().name());
        response.setUserId(user.getId());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");

        if (refreshToken == null || !jwtUtil.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        }

        // Extract email and role from refresh token
        String email = jwtUtil.extractUsername(refreshToken);
        String role = jwtUtil.extractRole(refreshToken);
        
        // Find user to get user ID
        User user = userService.findByEmail(email).orElseThrow();

        // Generate new access token with user ID in subject
        String newAccessToken = jwtUtil.generateTokenWithUserId(
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(), 
            15 * 60 * 1000  // 15 minutes
        );

        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }
}
