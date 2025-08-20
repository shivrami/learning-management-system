package com.rs.Learnin_Management_System.student.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentCourseDetailDto {
    private Long courseId;
    private String title;
    private String description;
    private String thumbnail;
    private String instructorName;
    private String videoUrl;
    private Integer progress;
    private Double progressPercentage;
    private Boolean isCompleted;
    private List<CourseModuleDTO> modules;
    private EnrollmentInfoDto enrollmentInfo;
}