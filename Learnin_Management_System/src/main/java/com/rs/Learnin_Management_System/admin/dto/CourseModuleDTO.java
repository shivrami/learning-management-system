package com.rs.Learnin_Management_System.admin.dto;



import jakarta.persistence.Column;
import lombok.Data;

@Data
public class CourseModuleDTO {
	 private String title;
	 private Long id;
	    
	    private String details;
	    private int serialnumber;
	    private Boolean isFree;
	    private Integer sequence;

	    private Long courseId;
	    
	    @Column(name = "content_count")
	    private Integer contentCount = 0;

	    @Column(name = "total_length")
	    private String totalLength; // in minutes


}
