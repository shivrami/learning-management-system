// StudentProgressRepository.java
package com.rs.Learnin_Management_System.student.repository;

import com.rs.Learnin_Management_System.student.entity.StudentProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentProgressRepository extends JpaRepository<StudentProgress, Long> {

    List<StudentProgress> findByUserIdAndCourseId(Long userId, Long courseId);

    Optional<StudentProgress> findByUserIdAndCourseIdAndModuleId(Long userId, Long courseId, Long moduleId);

    Optional<StudentProgress> findByUserIdAndCourseIdAndContentId(Long userId, Long courseId, Long contentId);

    @Query("SELECT p FROM StudentProgress p WHERE p.userId = :userId AND p.courseId = :courseId AND p.completed = true")
    List<StudentProgress> findCompletedProgressByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT p.moduleId FROM StudentProgress p WHERE p.userId = :userId AND p.courseId = :courseId AND p.moduleId IS NOT NULL AND p.completed = true")
    List<Long> findCompletedModulesByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT p.contentId FROM StudentProgress p WHERE p.userId = :userId AND p.courseId = :courseId AND p.contentId IS NOT NULL AND p.completed = true")
    List<Long> findCompletedContentByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT SUM(p.watchTimeMinutes) FROM StudentProgress p WHERE p.userId = :userId AND p.courseId = :courseId")
    Integer getTotalWatchTimeByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT AVG(p.completionPercentage) FROM StudentProgress p WHERE p.userId = :userId AND p.courseId = :courseId")
    Double getAverageProgressByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);
}