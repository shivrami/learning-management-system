package com.rs.Learnin_Management_System.student.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationDTO {
    
    @NotBlank(message = "Coupon code is required")
    private String couponCode;
    
    @NotNull(message = "Course ID is required")
    private Long courseId;
    
    @NotNull(message = "Original amount is required")
    private BigDecimal originalAmount;
}