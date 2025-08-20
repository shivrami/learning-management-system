package com.rs.Learnin_Management_System.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PopularCourseDTO {
    private Long courseId;
    private String courseTitle;
    private Long enrollmentCount;
}
