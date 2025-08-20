package com.rs.Learnin_Management_System.student.learning.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentLearningStatsDto {
    private Long studentId;
    private Integer totalLearningTimeMinutes;
    private Integer activitiesThisWeek;
    private Integer totalCompletedContent;
    private LocalDateTime lastActivityDate;
}