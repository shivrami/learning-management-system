package com.rs.Learnin_Management_System.student.learning.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearningStreakDto {
    private Long studentId;
    private Integer currentStreak;
    private Integer longestStreak;
    private LocalDate lastActivityDate;
    private Boolean streakActive;
    
    public Boolean getStreakActive() {
        if (lastActivityDate == null) return false;
        return lastActivityDate.equals(LocalDate.now()) || lastActivityDate.equals(LocalDate.now().minusDays(1));
    }
}