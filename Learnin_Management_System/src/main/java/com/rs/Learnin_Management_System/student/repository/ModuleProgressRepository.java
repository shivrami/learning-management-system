package com.rs.Learnin_Management_System.student.repository;

import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.student.entity.ModuleProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModuleProgressRepository extends JpaRepository<ModuleProgress, Long> {
    
    List<ModuleProgress> findByStudentAndCourseId(User student, Long courseId);
    
    ModuleProgress findByStudentAndModuleId(User student, Long moduleId);
    
    List<ModuleProgress> findByStudent(User student);
    
    boolean existsByStudentAndModuleId(User student, Long moduleId);
}
