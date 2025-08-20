package com.rs.Learnin_Management_System.student.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rs.Learnin_Management_System.student.entity.StudentLearningActivity;

@Repository
public interface StudentLearningActivityRepository extends JpaRepository<StudentLearningActivity, Long> {
    
    /**
     * Find activity by student and content
     */
    Optional<StudentLearningActivity> findByStudentIdAndContentId(Long studentId, Long contentId);
    
    /**
     * Get all activities for a student
     */
    List<StudentLearningActivity> findByStudentIdOrderByLastAccessedAtDesc(Long studentId);
    
    /**
     * Get recent activities for a student
     */
    @Query("SELECT sla FROM StudentLearningActivity sla " +
           "WHERE sla.studentId = :studentId " +
           "ORDER BY sla.lastAccessedAt DESC " +
           "LIMIT :limit")
    List<StudentLearningActivity> findRecentActivitiesByStudentId(@Param("studentId") Long studentId, @Param("limit") int limit);
    
    /**
     * Get total learning time for a student
     */
    @Query("SELECT COALESCE(SUM(sla.timeSpentMinutes), 0) FROM StudentLearningActivity sla WHERE sla.studentId = :studentId")
    Integer getTotalLearningTimeByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Count recent activities
     */
    @Query("SELECT COUNT(sla) FROM StudentLearningActivity sla " +
           "WHERE sla.studentId = :studentId AND sla.lastAccessedAt >= :since")
    Long countRecentActivitiesByStudentId(@Param("studentId") Long studentId, @Param("since") LocalDateTime since);
    
    /**
     * Check if student has activity on a specific date
     */
    @Query("SELECT CASE WHEN COUNT(sla) > 0 THEN true ELSE false END " +
           "FROM StudentLearningActivity sla " +
           "WHERE sla.studentId = :studentId AND DATE(sla.lastAccessedAt) = :date")
    boolean hasActivityOnDate(@Param("studentId") Long studentId, @Param("date") LocalDate date);
    
    /**
     * Get last activity date for a student
     */
    @Query("SELECT MAX(DATE(sla.lastAccessedAt)) FROM StudentLearningActivity sla WHERE sla.studentId = :studentId")
    LocalDate getLastActivityDate(@Param("studentId") Long studentId);
    
    /**
     * Get activities for a student in a specific course
     */
    @Query("SELECT sla FROM StudentLearningActivity sla " +
           "JOIN CourseChapterContent ccc ON sla.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE sla.studentId = :studentId AND cm.course.id = :courseId " +
           "ORDER BY sla.lastAccessedAt DESC")
    List<StudentLearningActivity> findByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
    
    /**
     * Get most accessed content for a student
     */
    @Query("SELECT sla FROM StudentLearningActivity sla " +
           "WHERE sla.studentId = :studentId " +
           "ORDER BY sla.accessCount DESC, sla.timeSpentMinutes DESC")
    List<StudentLearningActivity> findMostAccessedByStudentId(@Param("studentId") Long studentId);
}