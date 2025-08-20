package com.rs.Learnin_Management_System.student.serviceimpl;



import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import com.rs.Learnin_Management_System.student.dto.*;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;
import com.rs.Learnin_Management_System.student.repository.StudentEnrollmentRepository;
import com.rs.Learnin_Management_System.student.service.StudentContentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;



@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentContentServiceImpl implements  StudentContentService{
	

    @Value("${app.file.upload-dir:uploads/modules}")
    private String uploadDir;

    private final StudentEnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final CourseChapterContentRepository contentRepository;

    @Override
    public List<EnrolledCourseDto> getEnrolledCourses(Long studentId) {
        List<StudentEnrollment> enrollments = enrollmentRepository.findAllEnrolledCoursesByStudentId(studentId);
        
        return enrollments.stream()
                .map(this::mapToEnrolledCourseDto)
                .collect(Collectors.toList());
    }

    @Override
    public StudentCourseDetailDto getCourseDetails(Long studentId, Long courseId) {
    	
        // Verify enrollment
    	StudentEnrollment enrollment = enrollmentRepository.findCompletedPaidEnrollment(studentId, courseId)
    		    .orElseThrow(() -> new RuntimeException("Student is not enrolled in this course or payment not completed"));

        Course course = enrollment.getCourse();
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequence(courseId);

        StudentCourseDetailDto courseDetail = new StudentCourseDetailDto();
        courseDetail.setCourseId(course.getId());
        courseDetail.setTitle(course.getTitle());
        courseDetail.setDescription(course.getDescription());
        courseDetail.setThumbnail(course.getThumbnail());
        courseDetail.setInstructorName(course.getInstructor().getFullname());
        courseDetail.setVideoUrl(course.getVideoUrl());
        courseDetail.setProgress(enrollment.getProgress());
        courseDetail.setProgressPercentage(enrollment.getProgressPercentage());
        courseDetail.setIsCompleted(enrollment.getIsCompleted());

        // Map modules
        List<CourseModuleDTO> moduleDtos = modules.stream()
                .map(module -> mapToModuleDto(module, true)) // All modules accessible for enrolled students
                .collect(Collectors.toList());
        courseDetail.setModules(moduleDtos);

        // Set enrollment info
        courseDetail.setEnrollmentInfo(mapToEnrollmentInfoDto(enrollment));

        return courseDetail;
    }

//    @Override
//    public boolean isStudentEnrolled(Long studentId, Long courseId) {
//        return enrollmentRepository.existsByStudentIdAndCourseIdAndCompleted(studentId, courseId);
//    }

    @Override
    public CourseModuleDTO getModuleContent(Long studentId, Long courseId, Long moduleId) {
        // Verify enrollment first
        if (!isStudentEnrolled(studentId, courseId)) {
            throw new RuntimeException("Student is not enrolled in this course");
        }

        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (!module.getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Module does not belong to this course");
        }

        return mapToModuleDto(module, true);
    }

    @Override
    public CourseContentDTO getContentDetails(Long studentId, Long courseId, Long contentId) {
        // Verify enrollment first
        if (!isStudentEnrolled(studentId, courseId)) {
            throw new RuntimeException("Student is not enrolled in this course");
        }

        CourseChapterContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));

        if (!content.getModule().getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Content does not belong to this course");
        }

        return mapToContentDto(content, true);
    }

    @Override
    @Transactional
    public void markContentAsCompleted(Long studentId, Long courseId, Long contentId) {
        // Verify enrollment
        StudentEnrollment enrollment = enrollmentRepository.findByStudentIdAndCourseIdAndIsCompletedTrue(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Student is not enrolled in this course"));

        // Here you would implement logic to track completed content
        // This might require a separate entity like StudentContentProgress
        // For now, we'll update the overall course progress

        // Calculate new progress based on completed content
        Double newProgress = calculateCourseProgress(courseId, studentId);
        enrollment.setProgress(newProgress.intValue());
        enrollment.setProgressPercentage(newProgress);

        if (newProgress >= 100.0) {
            enrollment.setIsCompleted(true);
            enrollment.setCompletedAt(java.time.LocalDateTime.now());
        }

        enrollmentRepository.save(enrollment);
    }

    @Override
    public Double getCourseProgress(Long studentId, Long courseId) {
        StudentEnrollment enrollment = enrollmentRepository.findByStudentIdAndCourseIdAndIsCompletedTrue(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Student is not enrolled in this course"));

        return enrollment.getProgressPercentage() != null ? enrollment.getProgressPercentage() : 0.0;
    }

    // Private helper methods
    private EnrolledCourseDto mapToEnrolledCourseDto(StudentEnrollment enrollment) {
        Course course = enrollment.getCourse();
        EnrolledCourseDto dto = new EnrolledCourseDto();
        dto.setCourseId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnail(course.getThumbnail());
        dto.setInstructorName(course.getInstructor().getFullname());
       // dto.setOriginalPrice(enrollment.getOriginalPrice());
        dto.setFinalAmount(enrollment.getFinalAmount());
        dto.setEnrolledAt(enrollment.getEnrolledAt());
        dto.setProgress(enrollment.getProgress());
        dto.setProgressPercentage(enrollment.getProgressPercentage());
        dto.setIsCompleted(enrollment.getIsCompleted());

        // Get module count and total duration
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequence(course.getId());
        dto.setTotalModules(modules.size());
        dto.setTotalDuration(calculateTotalDuration(modules));

        return dto;
    }

    private CourseModuleDTO mapToModuleDto(CourseModule module, boolean isAccessible) {
        CourseModuleDTO dto = new CourseModuleDTO();
        dto.setId(module.getId());
        dto.setTitle(module.getTitle());
        dto.setContentCount(module.getContentCount());
        dto.setTotalLength(module.getTotalLength());
        dto.setIsFree(module.getIsFree());
        dto.setDetails(module.getDetails());
        dto.setSerialNumber(module.getSerialNumber());
        dto.setSequence(module.getSequence());
        dto.setAccessible(isAccessible);

        if (isAccessible) {
            List<CourseChapterContent> contents = contentRepository.findByModuleIdOrderBySequence(module.getId());
            List<CourseContentDTO> contentDtos = contents.stream()
                    .map(content -> mapToContentDto(content, true))
                    .collect(Collectors.toList());
            dto.setContents(contentDtos);
        }

        return dto;
    }

    private CourseContentDTO mapToContentDto(CourseChapterContent content, boolean isAccessible) {
        CourseContentDTO dto = new CourseContentDTO();
        dto.setId(content.getId());
        dto.setTitle(content.getTitle());
        dto.setSequence(content.getSequence());
        dto.setFileType(content.getFileType());
        dto.setFree(content.isFree());
        dto.setDurationMinutes(content.getDurationMinutes());
        dto.setAccessible(isAccessible);

        // Only provide file path if accessible
        if (isAccessible) {
            dto.setFilePath(content.getFilePath());
        }

        // Here you would check if student has completed this content
        // This requires additional logic/entity for tracking progress
        dto.setCompleted(false); // Placeholder

        return dto;
    }

    private EnrollmentInfoDto mapToEnrollmentInfoDto(StudentEnrollment enrollment) {
        EnrollmentInfoDto dto = new EnrollmentInfoDto();
        dto.setEnrollmentId(enrollment.getId());
        dto.setEnrolledAt(enrollment.getEnrolledAt());
        //dto.setOriginalPrice(enrollment.getOriginalPrice());
        dto.setFinalAmount(enrollment.getFinalAmount());
        dto.setPaymentMethod(enrollment.getPaymentMethod());
        dto.setTransactionId(enrollment.getTransactionId());

        // Calculate total content count
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequence(enrollment.getCourse().getId());
      
        
        int totalContent = modules.stream()
                .mapToInt(module -> contentRepository.findByModuleId(module.getId()).size())
                .sum();

        dto.setTotalContentCount(totalContent);

        // Placeholder for completed content count
    //    dto.setCompletedContentCount(0);

        return dto;
    }

    private String calculateTotalDuration(List<CourseModule> modules) {
        // Simple implementation - you might want to make this more sophisticated
        return modules.size() + " modules";
    }

    private Double calculateCourseProgress(Long courseId, Long studentId) {
        // Placeholder implementation
        // You would implement actual progress calculation based on completed content
        return 0.0;
    }

	@Override
	public boolean isStudentEnrolled(Long studentId, Long courseId) {
		 return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
	}


	@Override
	public Resource getContentResource(Long contentId) {
	    try {
	        log.debug("Getting content resource for content: {}", contentId);

	        CourseChapterContent content = contentRepository.findById(contentId)
	                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

	        String filePath = content.getFilePath();
	        if (filePath == null || filePath.isEmpty()) {
	            throw new ResourceNotFoundException("File path not found for content");
	        }

	        Path path = filePath.startsWith("/") ?
	                Paths.get(filePath) :
	                Paths.get(uploadDir, filePath);

	        if (!Files.exists(path)) {
	            throw new ResourceNotFoundException("File not found: " + path);
	        }

	        return new FileSystemResource(path);
	    } catch (io.jsonwebtoken.io.IOException e) {
	        throw new RuntimeException("Error accessing file", e);  // Convert to unchecked exception
	    }
	}

    @Override
    public boolean hasAccessToContent(Long studentId, Long contentId) {
        log.debug("Checking access to content: {} for student: {}", contentId, studentId);
        
        CourseChapterContent content = contentRepository.findById(contentId)
                .orElse(null);
        
        if (content == null) {
            return false;
        }

        // Check if it's free content
        if (content.isFree()) {
            return true;
        }

        // Check if student is enrolled in the course
        Long courseId = content.getModule().getCourse().getId();
        return isStudentEnrolled(studentId, courseId);
    }
	
	
	   @Override
	    public CourseContentDTO getContentById(Long contentId) {
	        log.debug("Getting content by ID: {}", contentId);
	        
	        CourseChapterContent content = contentRepository.findById(contentId)
	                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

	        return mapToContentDto(content, true, false); // Default to not completed
	    }
	   
	   private CourseContentDTO mapToContentDto(CourseChapterContent content, boolean isAccessible, boolean isCompleted) {
	        CourseContentDTO dto = new CourseContentDTO();
	        dto.setId(content.getId());
	        dto.setTitle(content.getTitle());
	        dto.setSequence(content.getSequence());
	        dto.setFileType(content.getFileType());
	        dto.setFree(content.isFree());
	        dto.setDurationMinutes(content.getDurationMinutes());
	        dto.setModuleId(content.getModule().getId());
	        dto.setModuleTitle(content.getModule().getTitle());
	        dto.setAccessible(isAccessible);
	        dto.setCompleted(isCompleted);

	        // Only provide file path if accessible
	        if (isAccessible) {
	            dto.setFilePath(content.getFilePath());
	        }

	        return dto;
	    }


}