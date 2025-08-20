package com.rs.Learnin_Management_System.student.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentStatsDTO {
    private Long totalEnrollments;
    private Long completedEnrollments;
    private Long activeEnrollments;
    private BigDecimal totalRevenue;
    private Double completionRate;
}
