package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModuleContentDTO {
    private Long id;
    private String title;
    private String fileType;
    private String filePath;
    private Integer sequence;
    private Integer durationMinutes;
    private Boolean isCompleted;
    private Double completionPercentage;
    private Integer watchTimeMinutes;
}