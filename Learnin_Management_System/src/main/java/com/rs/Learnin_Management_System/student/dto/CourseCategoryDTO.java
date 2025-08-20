package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseCategoryDTO {
    private Long id;
    private String name;
    private String description;
    private Integer courseCount;
    private String iconUrl;
}