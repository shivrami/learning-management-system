package com.rs.Learnin_Management_System.student.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrolledCourseDto {
    private Long courseId;
    private String title;
    private String description;
    private String thumbnail;
    private String instructorName;
    private BigDecimal originalPrice;
    private BigDecimal finalAmount;
    private LocalDateTime enrolledAt;
    private Integer progress;
    private Double progressPercentage;
    private Boolean isCompleted;
    private Integer totalModules;
    private String totalDuration;
}
