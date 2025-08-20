package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class StudentContentDTO {
    private Long id;
    private String title;
    private Integer sequence;
    private String fileType;
    private Boolean isFree;
    private Integer durationMinutes;
    private Long moduleId;
    
    // Progress tracking fields
    private Integer progressPercentage;
    private Boolean completed;
    private Integer timeSpent;
    private LocalDateTime lastAccessed;
    
    // Access control fields
    private Boolean hasAccess;
    private Boolean requiresEnrollment;
}