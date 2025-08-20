package com.rs.Learnin_Management_System.student.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.enums.CourseStatus;
import com.rs.Learnin_Management_System.repository.UserRepository;
import com.rs.Learnin_Management_System.student.dto.CourseContentDTO;
import com.rs.Learnin_Management_System.student.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.student.dto.EnrolledCourseDto;
import com.rs.Learnin_Management_System.student.dto.StudentCourseDTO;
import com.rs.Learnin_Management_System.student.dto.StudentCourseDetailDto;
import com.rs.Learnin_Management_System.student.dto.StudentCourseModuleDTO;

public interface StudentContentService {
    
	  
    /**
     * Get all enrolled courses for a student
     */
    List<EnrolledCourseDto> getEnrolledCourses(Long studentId);
    
    /**
     * Get detailed course content for enrolled student
     */
    StudentCourseDetailDto getCourseDetails(Long studentId, Long courseId);
    
    /**
     * Check if student is enrolled in a course
     */
    boolean isStudentEnrolled(Long studentId, Long courseId);
    
    /**
     * Get specific module content for enrolled student
     */
    CourseModuleDTO getModuleContent(Long studentId, Long courseId, Long moduleId);
    
    /**
     * Get specific content details for enrolled student
     */
    CourseContentDTO getContentDetails(Long studentId, Long courseId, Long contentId);
    
    /**
     * Mark content as completed for student
     */
    void markContentAsCompleted(Long studentId, Long courseId, Long contentId);

	Double getCourseProgress(Long studentId, Long courseId);

	Resource getContentResource(Long contentId);

	boolean hasAccessToContent(Long studentId, Long contentId);

	CourseContentDTO getContentById(Long contentId);
    
    /**
     * Get student progress for a course
     */
}
