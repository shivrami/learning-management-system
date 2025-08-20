package com.rs.Learnin_Management_System.student.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContentProgressDTO {
    private Long contentId;
    private String contentTitle;
    private String fileType;
    private Integer durationMinutes;
    private Integer watchTimeMinutes;
    private Boolean completed;
    private LocalDateTime lastWatched;
    private Double completionPercentage;
}