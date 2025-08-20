package com.rs.Learnin_Management_System.student.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentInfoDto {
    private Long enrollmentId;
    private LocalDateTime enrolledAt;
    private BigDecimal originalPrice;
    private BigDecimal finalAmount;
    private String paymentMethod;
    private String transactionId;
    private Integer totalContentCount;
    private Long completedContentCount;
}
