package com.rs.Learnin_Management_System.student.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "student_learning_activity",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "content_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentLearningActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "content_id", nullable = false)
    private Long contentId;
    
    @Column(name = "first_accessed_at")
    private LocalDateTime firstAccessedAt;
    
    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;
    
    @Column(name = "access_count", columnDefinition = "INTEGER DEFAULT 0")
    private Integer accessCount = 0;
    
    @Column(name = "time_spent_minutes", columnDefinition = "INTEGER DEFAULT 0")
    private Integer timeSpentMinutes = 0;
    
    @Column(name = "watch_time_minutes", columnDefinition = "INTEGER DEFAULT 0")
    private Integer watchTimeMinutes = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (firstAccessedAt == null) {
            firstAccessedAt = LocalDateTime.now();
        }
        if (lastAccessedAt == null) {
            lastAccessedAt = LocalDateTime.now();
        }
        accessCount = 1;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        lastAccessedAt = LocalDateTime.now();
        if (accessCount == null) {
            accessCount = 1;
        } else {
            accessCount++;
        }
    }
}