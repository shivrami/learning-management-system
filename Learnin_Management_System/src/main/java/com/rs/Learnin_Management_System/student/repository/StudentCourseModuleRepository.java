package com.rs.Learnin_Management_System.student.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;

import java.util.List;

@Repository
public interface StudentCourseModuleRepository extends JpaRepository<CourseModule, Long> {
    
    // Find all modules by course ordered by sequence
    List<CourseModule> findByCourseAndDeletedDateIsNullOrderBySequenceAsc(Course course);
    
    // Find modules by course id
    @Query("SELECT m FROM CourseModule m WHERE m.course.id = :courseId AND m.deletedDate IS NULL ORDER BY m.sequence ASC")
    List<CourseModule> findByCourseIdOrderBySequence(@Param("courseId") Long courseId);
    
    // Find free modules by course id
    @Query("SELECT m FROM CourseModule m WHERE m.course.id = :courseId AND m.isFree = true AND m.deletedDate IS NULL ORDER BY m.sequence ASC")
    List<CourseModule> findFreeByCourseId(@Param("courseId") Long courseId);
}