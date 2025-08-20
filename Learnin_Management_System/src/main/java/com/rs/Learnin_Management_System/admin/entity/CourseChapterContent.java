package com.rs.Learnin_Management_System.admin.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_content")
@Data
public class CourseChapterContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private Integer sequence;

    private String fileType;
    
    private boolean isFree;

   

    private Integer durationMinutes; // Duration in minutes

    private String filePath; // To store file name or path

    private LocalDateTime deletedDate;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private CourseModule module;

    public int getDurationMinutesOrZero() {
        return durationMinutes != null ? durationMinutes : 0;
    }

	
		
}
