package com.rs.Learnin_Management_System.student.service;

import com.rs.Learnin_Management_System.student.dto.*;
import com.rs.Learnin_Management_System.student.learning.dto.LearningStreakDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentDashboardDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentLearningStatsDto;

import org.springframework.core.io.Resource;

import java.util.List;
import java.util.Map;

/**
 * Service interface for comprehensive student learning functionality
 * Handles dashboard, course access, progress tracking, and content streaming
 */
public interface StudentLearningService {

    /**
     * Get complete student dashboard with enrolled courses and overall progress
     */
    StudentDashboardDto getStudentDashboard(Long studentId);

    /**
     * Get all enrolled courses for a student with progress information
     */
    List<EnrolledCourseDto> getEnrolledCourses(Long studentId);

    /**
     * Get complete course details with modules, content, and progress for enrolled student
     */
    StudentCourseDetailDto getCompleteCourseDetails(Long studentId, Long courseId);

    /**
     * Get module with all accessible content for enrolled student
     */
    CourseModuleDTO getModuleWithAllContent(Long studentId, Long courseId, Long moduleId);

    /**
     * Get content details for learning with accessibility check
     */
    CourseContentDTO getContentForLearning(Long studentId, Long courseId, Long contentId);

    /**
     * Mark content as completed and return updated progress information
     */
    Map<String, Object> markContentAsCompletedWithProgress(Long studentId, Long courseId, Long contentId);

    /**
     * Get detailed course progress with module-wise breakdown
     */
    CourseProgressDto getDetailedCourseProgress(Long studentId, Long courseId);

    /**
     * Get next accessible content in the learning sequence
     */
    CourseContentDTO getNextAccessibleContent(Long studentId, Long courseId, Long currentContentId);

    /**
     * Check if student is enrolled in a course
     */
    boolean isStudentEnrolled(Long studentId, Long courseId);

    /**
     * Check if student has access to a specific module
     */
    boolean hasModuleAccess(Long studentId, Long courseId, Long moduleId);

    /**
     * Check if student has access to specific content
     */
    boolean hasContentAccess(Long studentId, Long courseId, Long contentId);

    /**
     * Check if student has access to video content
     */
    boolean hasVideoAccess(Long studentId, Long contentId);

    /**
     * Check if student has access to file content
     */
    boolean hasFileAccess(Long studentId, Long contentId);

    /**
     * Get video resource for streaming
     */
    Resource getVideoResource(Long contentId);

    /**
     * Get file resource for download/preview
     */
    Resource getFileResource(Long contentId);

    /**
     * Get content details by ID
     */
    CourseContentDTO getContentById(Long contentId);

    /**
     * Track learning time spent on content
     */
    void trackLearningTime(Long studentId, Long contentId, Map<String, Object> timeData);

    /**
     * Get student's learning statistics
     */
    StudentLearningStatsDto getLearningStats(Long studentId);

    /**
     * Get recently accessed content for student
     */
    List<CourseContentDTO> getRecentlyAccessedContent(Long studentId, int limit);

    /**
     * Get student's learning streak information
     */
    LearningStreakDto getLearningStreak(Long studentId);

    /**
     * Update student's last activity timestamp
     */
    void updateLastActivity(Long studentId, Long contentId);

	CourseContentDTO getContentWithFileAccess(Long studentId, Long courseId, Long contentId);

	


}