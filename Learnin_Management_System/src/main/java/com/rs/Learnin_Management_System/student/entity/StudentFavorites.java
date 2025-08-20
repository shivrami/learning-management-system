package com.rs.Learnin_Management_System.student.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_favorites")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentFavorites {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "added_date", nullable = false)
    private LocalDateTime addedDate;

    @PrePersist
    public void prePersist() {
        this.addedDate = LocalDateTime.now();
    }
}