
package com.rs.Learnin_Management_System.student.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Student Content Progress Entity
@Entity
@Table(name = "student_content_progress", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "content_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentContentProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "content_id", nullable = false)
    private Long contentId;
    
    @Column(name = "progress", columnDefinition = "DOUBLE DEFAULT 0.0")
    private Double progress = 0.0;
    
    @Column(name = "completed", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean completed = false;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;
    
    @Column(name = "time_spent_minutes", columnDefinition = "INTEGER DEFAULT 0")
    private Integer timeSpentMinutes = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        lastAccessedAt = LocalDateTime.now();
    }
}