package com.rs.Learnin_Management_System.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseContentDTO {
    private Long id;
    private String title;
    private Integer sequence;
    private String fileType;
    private Integer durationMinutes;
    private String filePath;
    private Long moduleId;
    private String moduleTitle;
    private boolean accessible;
    private boolean completed;
    private boolean free;
    
    // Progress tracking fields
    private Double progress;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;
    private LocalDateTime startedAt;
    private Integer timeSpentMinutes;
    
    // Learning activity fields
    private Integer accessCount;
    private Integer watchTimeMinutes;
    
    // Navigation fields
    private boolean hasNext;
    private boolean hasPrevious;
    private Long nextContentId;
    private Long previousContentId;
    
    
    
    private String moduleUrl; // Direct URL to module file
    private String streamUrl; // API streaming URL
    private String previewUrl; // API preview URL
    private String downloadUrl; // API download URL
    private Boolean directAccessAvailable = false; // Whether direct access is possible
	public boolean isDirectAccessAvailable() {
		// TODO Auto-generated method stub
		return false;
	}
    
}