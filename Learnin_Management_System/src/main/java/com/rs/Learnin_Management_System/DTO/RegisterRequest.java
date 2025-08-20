package com.rs.Learnin_Management_System.DTO;

import com.rs.Learnin_Management_System.entity.Role;

import lombok.Data;

@Data
public class RegisterRequest {
    private String fullname;
    private String email;
    private String password;
    private String phone;
    private Role role;
    
}
