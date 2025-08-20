package com.rs.Learnin_Management_System.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
    List<CourseModule> findByCourseIdAndDeletedDateIsNull(Long courseId);

    int countByCourseIdAndDeletedDateIsNull(Long courseId);

    @Query("SELECT MAX(m.serialNumber) FROM CourseModule m WHERE m.course.id = :courseId AND m.deletedDate IS NULL")
    Optional<Integer> findMaxSerialNumberByCourseId(@Param("courseId") Long courseId);
    List<CourseModule> findByCourseOrderBySerialNumberAsc(Course course);

	List<CourseModule> findByCourseIdOrderBySequenceAsc(Long courseId);

	List<CourseModule> findByCourseIdAndDeletedDateIsNullOrderBySerialNumber(Long courseId);
	  
    // New methods for student functionality
    List<CourseModule> findByCourseIdOrderBySequence(Long courseId);
    
    @Query("SELECT COUNT(m) FROM CourseModule m WHERE m.course.id = :courseId")
    Integer countByCourseId(@Param("courseId") Long courseId);
    
    @Query("SELECT m FROM CourseModule m WHERE m.course.id = :courseId AND m.deletedDate IS NULL ORDER BY m.sequence")
    List<CourseModule> findActiveByCourseIdOrderBySequence(@Param("courseId") Long courseId);


	
}

