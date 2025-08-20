package com.rs.Learnin_Management_System.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentPerformanceDTO {
    private Long studentId;
    private String studentName;
    private Long totalEnrollments;
    private Long completedEnrollments;
    private Double completionRate;
}

