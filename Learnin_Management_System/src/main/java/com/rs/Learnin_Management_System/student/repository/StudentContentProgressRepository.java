package com.rs.Learnin_Management_System.student.repository;


import com.rs.Learnin_Management_System.student.entity.StudentContentProgress;
import com.rs.Learnin_Management_System.student.entity.StudentLearningActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Student Content Progress Repository
@Repository
public interface StudentContentProgressRepository extends JpaRepository<StudentContentProgress, Long> {
    
    /**
     * Find progress record by student and content
     */
    Optional<StudentContentProgress> findByStudentIdAndContentId(Long studentId, Long contentId);
    
    /**
     * Check if content is completed by student
     */
    boolean existsByStudentIdAndContentIdAndCompleted(Long studentId, Long contentId, Boolean completed);
    
    /**
     * Get all completed content for a student
     */
    List<StudentContentProgress> findByStudentIdAndCompleted(Long studentId, Boolean completed);
    
    /**
     * Count completed content by student
     */
    @Query("SELECT COUNT(scp) FROM StudentContentProgress scp WHERE scp.studentId = :studentId AND scp.completed = true")
    Long countCompletedContentByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Count completed content by student and course
     */
    @Query("SELECT COUNT(scp) FROM StudentContentProgress scp " +
           "JOIN CourseChapterContent ccc ON scp.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE scp.studentId = :studentId AND cm.course.id = :courseId AND scp.completed = true")
    Long countCompletedContentByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
    
    /**
     * Count completed content by student and module
     */
    @Query("SELECT COUNT(scp) FROM StudentContentProgress scp " +
           "JOIN CourseChapterContent ccc ON scp.contentId = ccc.id " +
           "WHERE scp.studentId = :studentId AND ccc.module.id = :moduleId AND scp.completed = true")
    Long countCompletedContentByStudentAndModule(@Param("studentId") Long studentId, @Param("moduleId") Long moduleId);
    
    /**
     * Get progress for all content in a course
     */
    @Query("SELECT scp FROM StudentContentProgress scp " +
           "JOIN CourseChapterContent ccc ON scp.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE scp.studentId = :studentId AND cm.course.id = :courseId")
    List<StudentContentProgress> findByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
    
    /**
     * Get progress for all content in a module
     */
    @Query("SELECT scp FROM StudentContentProgress scp " +
           "JOIN CourseChapterContent ccc ON scp.contentId = ccc.id " +
           "WHERE scp.studentId = :studentId AND ccc.module.id = :moduleId")
    List<StudentContentProgress> findByStudentIdAndModuleId(@Param("studentId") Long studentId, @Param("moduleId") Long moduleId);
    
    /**
     * Get recently completed content
     */
    @Query("SELECT scp FROM StudentContentProgress scp " +
           "WHERE scp.studentId = :studentId AND scp.completed = true " +
           "ORDER BY scp.completedAt DESC")
    List<StudentContentProgress> findRecentlyCompletedByStudentId(@Param("studentId") Long studentId);
}