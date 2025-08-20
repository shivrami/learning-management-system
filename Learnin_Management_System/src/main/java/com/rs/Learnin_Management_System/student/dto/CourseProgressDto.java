package com.rs.Learnin_Management_System.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressDto {
    private Long courseId;
    private String courseTitle;
    private Double overallProgress;
    private Boolean isCompleted;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
    private List<ModuleProgressDTO> moduleProgress;
    private Integer totalContent;
    private Integer completedContent;
    private Integer remainingContent;
}