package com.rs.Learnin_Management_System.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.service.UserService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/instructors")
    public List<User> getAllInstructors() {
        return userService.getAllInstructors();
    }
}
