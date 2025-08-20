package com.rs.Learnin_Management_System.student.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentProgressDTO {
    
    @NotNull(message = "Enrollment ID is required")
    private Long enrollmentId;
    
    @Min(value = 0, message = "Progress cannot be negative")
    @Max(value = 100, message = "Progress cannot exceed 100")
    private Integer progress;
    
    private Boolean isCompleted;
}