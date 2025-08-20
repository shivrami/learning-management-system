package com.rs.Learnin_Management_System.admin.controller;

import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.rs.Learnin_Management_System.entity.Status;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // ✅ Get all users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }

    // ✅ Get user by ID
    @GetMapping("/user/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        return userOpt.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/user/{id}/status")
    public ResponseEntity<String> updateUserStatus(@PathVariable Long id, @RequestParam("status") String statusValue) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            try {
                Status newStatus = Status.valueOf(statusValue); // Converts string to enum
                user.setStatus(newStatus);
                userRepository.save(user);
                return ResponseEntity.ok("User status updated to: " + newStatus);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid status. Allowed: Active, Inactive");
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
    }
}