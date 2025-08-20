package com.rs.Learnin_Management_System.student.repository;

import com.rs.Learnin_Management_System.student.entity.StudentContentProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContentProgressRepository extends JpaRepository<StudentContentProgress, Long> {
    
    Optional<StudentContentProgress> findByStudentIdAndContentId(Long studentId, Long contentId);
    
    List<StudentContentProgress> findByStudentIdOrderByLastAccessedAtDesc(Long studentId);

    
    @Query("SELECT cp FROM StudentContentProgress cp " +
           "JOIN CourseChapterContent ccc ON cp.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE cp.studentId = :studentId AND cm.course.id = :courseId")
    List<StudentContentProgress> findByStudentIdAndCourseId(@Param("studentId") Long studentId, 
                                                            @Param("courseId") Long courseId);
    
    @Query("SELECT COUNT(cp) FROM StudentContentProgress cp " +
           "JOIN CourseChapterContent ccc ON cp.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE cp.studentId = :studentId AND cm.course.id = :courseId AND cp.completed = true")
    Long countCompletedContentByCourse(@Param("studentId") Long studentId, 
                                       @Param("courseId") Long courseId);
    
    @Query("SELECT SUM(cp.timeSpentMinutes) FROM StudentContentProgress cp " +
           "JOIN CourseChapterContent ccc ON cp.contentId = ccc.id " +
           "JOIN CourseModule cm ON ccc.module.id = cm.id " +
           "WHERE cp.studentId = :studentId AND cm.course.id = :courseId")
    Long getTotalTimeSpentOnCourse(@Param("studentId") Long studentId, 
                                   @Param("courseId") Long courseId);
}
