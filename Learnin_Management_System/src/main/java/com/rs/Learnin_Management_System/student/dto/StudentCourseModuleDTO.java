// StudentModuleDTO.java
package com.rs.Learnin_Management_System.student.dto;

import java.util.List;

import lombok.Data;

@Data
public class StudentCourseModuleDTO {
	private Long id;
    private Integer sequence;
    private String title;
    private int contentCount;
    private int totalDurationMinutes;
    private String formattedDuration;
    private Boolean isFree;
    
   private List<StudentCourseDTO > contents;
    
    // Progress summary for the module
    private Integer completedContentCount;
    private Double progressPercentage;
	public void setContents(List<StudentContentDTO> contentDTOs) {
		// TODO Auto-generated method stub
		
	}
    
}
