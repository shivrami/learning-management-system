package com.rs.Learnin_Management_System.DTO;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}