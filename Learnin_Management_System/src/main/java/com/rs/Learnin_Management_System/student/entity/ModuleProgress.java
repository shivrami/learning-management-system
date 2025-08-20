package com.rs.Learnin_Management_System.student.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

import org.hibernate.annotations.Where;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;
import com.rs.Learnin_Management_System.entity.User;

@Entity
@Data
@Where(clause = "deleted_date IS NULL")
public class ModuleProgress extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "module_id")
    private Long moduleId;

    private Boolean isCompleted = false;
    private LocalDateTime completedAt;
}
