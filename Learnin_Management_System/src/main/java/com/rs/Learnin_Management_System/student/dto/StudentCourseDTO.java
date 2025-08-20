
// StudentCourseDTO.java
package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentCourseDTO {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String thumbnail;
    private Boolean isFree;
    private String instructorName;
    private String videoUrl;
    private String categoryName;
    private String difficultyLevel;
    private Double rating;
    private Integer totalReviews;
    private Integer totalStudents;
    private String duration;
    private LocalDateTime createdDate;
    private Boolean isEnrolled;
    private Boolean isFavorite;
    private Double progressPercentage;
    private List<CourseModuleDTO> modules;
}