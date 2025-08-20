package com.rs.Learnin_Management_System.student.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationResponseDTO {
    
    private Boolean isValid;
    private String message;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String couponType; // PERCENTAGE, FIXED_AMOUNT
    private BigDecimal discountValue;
}