package com.rs.Learnin_Management_System.admin.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class CourseChapterContentDto {

    private Long id;
    private String title;
    private Integer sequence;
    private String fileType;
    private Boolean isFree;
    private Integer durationMinutes;
    private Long moduleId;
    private MultipartFile file; // for uploads
}
