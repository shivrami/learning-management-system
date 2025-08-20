package com.rs.Learnin_Management_System.student.learning.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.rs.Learnin_Management_System.student.dto.EnrolledCourseDto;

// Student Dashboard DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentDashboardDto {
    private Long studentId;
    private Integer totalEnrolledCourses;
    private Integer completedCourses;
    private Integer inProgressCourses;
    private Double overallProgress;
    private List<EnrolledCourseDto> recentCourses;
    private StudentLearningStatsDto learningStats;
    private LearningStreakDto learningStreak;
}
