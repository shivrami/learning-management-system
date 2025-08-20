package com.rs.Learnin_Management_System.student.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Request DTO for enrollment
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentRequestDTO {
    
    @NotNull(message = "Course ID is required")
    private Long courseId;
    
    @NotBlank(message = "Payment method is required")
    @Pattern(regexp = "^(card|upi|netbanking)$", message = "Invalid payment method")
    private String paymentMethod;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    
    private BigDecimal originalPrice;
    
    
    private String couponCode;
    
    // Card payment details (optional, based on payment method)
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    private String cardholderName;
    
    // UPI payment details (optional)
    private String upiId;
}