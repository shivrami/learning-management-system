package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseModuleDTO {
    private Long id;
  
    private String duration;
    private Boolean isCompleted;
    private Double progressPercentage;
    private Long moduleId;
    
    private String title;
    private Integer contentCount;
    private String totalLength;
    private Boolean isFree;
    private String details;
    private Integer serialNumber;
    private Integer sequence;
    private List<CourseContentDTO> contents;
    private boolean isAccessible;
}

