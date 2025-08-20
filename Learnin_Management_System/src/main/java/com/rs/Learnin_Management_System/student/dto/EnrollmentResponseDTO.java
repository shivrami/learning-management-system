package com.rs.Learnin_Management_System.student.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponseDTO {
    
    private Long id;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseTitle;
    private String paymentMethod;
    private Boolean isCompleted;
    private String couponCode;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private StudentEnrollment.PaymentStatus paymentStatus;
    private String transactionId;
    private Integer progress;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime enrolledAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedAt;
}