package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ModuleProgressDTO {
	private Long moduleId;
    private String moduleTitle;
    private Integer totalContent;
    private Integer completedContent;
    private Double progressPercentage;
    private Boolean isCompleted;
}