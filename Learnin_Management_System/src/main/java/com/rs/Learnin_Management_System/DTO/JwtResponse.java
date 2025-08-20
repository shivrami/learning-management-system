package com.rs.Learnin_Management_System.DTO;

import lombok.Data;

@Data
public class JwtResponse {
	private Long userId; 
    private String token;
    private String role;
    private String fullname;
    private String refreshToken;
}