//package com.rs.Learnin_Management_System.service;
//
//
//
//import com.rs.Learnin_Management_System.student.dto.StudentContentDTO;
//import com.rs.Learnin_Management_System.student.dto.StudentCourseDTO;
//import com.rs.Learnin_Management_System.student.dto.StudentCourseModuleDTO;
//import com.rs.Learnin_Management_System.admin.entity.Course;
//import com.rs.Learnin_Management_System.admin.entity.CourseModule;
//import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
//import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
//import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
//import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
//import com.rs.Learnin_Management_System.student.repository.EnrollmentRepository;
//import com.rs.Learnin_Management_System.student.repository.ContentProgressRepository;
//import com.rs.Learnin_Management_System.student.entity.ContentProgress;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.UrlResource;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.io.IOException;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//@Transactional
//public class StudentContentService {
//    
//    private final CourseRepository courseRepository;
//    private final CourseModuleRepository moduleRepository;
//    private final CourseChapterContentRepository contentRepository;
//    private final EnrollmentRepository enrollmentRepository;
//    private final ContentProgressRepository progressRepository;
//    
//    @Value("${app.upload.dir:./uploads/modules}")
//    private String uploadDir;
//    
//    public StudentCourseDTO getCourseContentForStudent(Long courseId, Long studentId) {
//        Course course = courseRepository.findById(courseId)
//                .orElseThrow(() -> new RuntimeException("Course not found"));
//        
//        // Verify enrollment
//        if (!isStudentEnrolledInCourse(studentId, courseId)) {
//            throw new RuntimeException("Student not enrolled in this course");
//        }
//        
//        StudentCourseDTO courseDTO = mapCourseToDTO(course);
//        
//        // Get modules with content, filtered by enrollment status
//        List<StudentCourseModuleDTO> modules = getModulesForCourse(courseId, studentId);
//        courseDTO.setModules(modules);
//        
//        return courseDTO;
//    }
//    
//    public StudentCourseModuleDTO getModuleContentForStudent(Long moduleId, Long studentId) {
//        CourseModule module = moduleRepository.findById(moduleId)
//                .orElseThrow(() -> new RuntimeException("Module not found"));
//        
//        // Verify student access through enrollment
//        if (!hasStudentAccessToModule(studentId, moduleId)) {
//            throw new RuntimeException("Access denied to this module");
//        }
//        
//        return mapModuleToDTO(module, studentId);
//    }
//    
//    public boolean hasStudentAccessToModule(Long studentId, Long moduleId) {
//        CourseModule module = moduleRepository.findById(moduleId)
//                .orElseThrow(() -> new RuntimeException("Module not found"));
//        
//        return isStudentEnrolledInCourse(studentId, module.getCourse().getId());
//    }
//    
//    public boolean hasStudentAccessToContent(Long studentId, Long contentId) {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        // Allow access if content is free for preview OR student is enrolled
//        return content.isFree() || 
//               isStudentEnrolledInCourse(studentId, content.getModule().getCourse().getId());
//    }
//    
//    public boolean isContentFreeForPreview(Long contentId) {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        return content.isFree();
//    }
//    
//    public StudentContentDTO getContentPreview(Long contentId) {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        if (!content.isFree()) {
//            throw new RuntimeException("Content not available for preview");
//        }
//        
//        return mapContentToDTO(content, null); // No student-specific data for preview
//    }
//    
//    public StudentContentDTO getContentInfo(Long contentId) {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        return mapContentToDTO(content, null);
//    }
//    
//    public Resource getVideoResource(Long contentId, String rangeHeader) throws IOException {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        if (!"video".equalsIgnoreCase(content.getFileType())) {
//            throw new RuntimeException("Content is not a video");
//        }
//        
//        Path filePath = Paths.get(uploadDir, content.getFilePath());
//        Resource resource = new UrlResource(filePath.toUri());
//        
//        if (!resource.exists() || !resource.isReadable()) {
//            throw new RuntimeException("Video file not found or not readable");
//        }
//        
//        return resource;
//    }
//    
//    public Resource getContentFile(Long contentId) throws IOException {
//        CourseChapterContent content = contentRepository.findById(contentId)
//                .orElseThrow(() -> new RuntimeException("Content not found"));
//        
//        Path filePath = Paths.get(uploadDir, content.getFilePath());
//        Resource resource = new UrlResource(filePath.toUri());
//        
//        if (!resource.exists() || !resource.isReadable()) {
//            throw new RuntimeException("File not found or not readable");
//        }
//        
//        return resource;
//    }
//    
//    public void trackContentProgress(Long studentId, Long contentId, Integer progressPercentage, Integer timeSpent) {
//        // Find existing progress or create new
//        ContentProgress progress = progressRepository
//                .findByStudentIdAndContentId(studentId, contentId)
//                .orElse(new ContentProgress());
//        
//        progress.setStudentId(studentId);
//        progress.setContentId(contentId);
//        progress.setProgressPercentage(Math.max(progress.getProgressPercentage() != null ? 
//                                               progress.getProgressPercentage() : 0, progressPercentage));
//        progress.setTimeSpent((progress.getTimeSpent() != null ? progress.getTimeSpent() : 0) + timeSpent);
//        progress.setLastAccessed(LocalDateTime.now());
//        
//        // Mark as completed if 100% progress
//        if (progressPercentage >= 100) {
//            progress.setCompleted(true);
//            progress.setCompletedAt(LocalDateTime.now());
//        }
//        
//        progressRepository.save(progress);
//        
//        log.info("Progress tracked for student {} on content {}: {}%", 
//                studentId, contentId, progressPercentage);
//    }
//    
//    public Map<String, Object> getCourseProgress(Long studentId, Long courseId) {
//        List<CourseChapterContent> allCourseContent = contentRepository
//                .findByModule_Course_IdOrderByModule_SequenceAscSequenceAsc(courseId);
//        
//        List<ContentProgress> studentProgress = progressRepository
//                .findByStudentIdAndCourseId(studentId, courseId);
//        
//        Map<Long, ContentProgress> progressMap = studentProgress.stream()
//                .collect(Collectors.toMap(ContentProgress::getContentId, cp -> cp));
//        
//        int totalContent = allCourseContent.size();
//        int completedContent = (int) studentProgress.stream()
//                .filter(ContentProgress::getCompleted)
//                .count();
//        
//        double overallProgress = totalContent > 0 ? 
//                                (double) completedContent / totalContent * 100 : 0;
//        
//        Map<String, Object> result = new HashMap<>();
//        result.put("totalContent", totalContent);
//        result.put("completedContent", completedContent);
//        result.put("overallProgress", Math.round(overallProgress * 100.0) / 100.0);
//        result.put("contentProgress", allCourseContent.stream().map(content -> {
//            ContentProgress cp = progressMap.get(content.getId());
//            Map<String, Object> contentProgress = new HashMap<>();
//            contentProgress.put("contentId", content.getId());
//            contentProgress.put("title", content.getTitle());
//            contentProgress.put("progressPercentage", cp != null ? cp.getProgressPercentage() : 0);
//            contentProgress.put("completed", cp != null ? cp.getCompleted() : false);
//            contentProgress.put("timeSpent", cp != null ? cp.getTimeSpent() : 0);
//            contentProgress.put("lastAccessed", cp != null ? cp.getLastAccessed() : null);
//            return contentProgress;
//        }).collect(Collectors.toList()));
//        
//        return result;
//    }
//    
//    private boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
//        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
//    }
//
//    
//    private List<StudentCourseModuleDTO> getModulesForCourse(Long courseId, Long studentId) {
//        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequenceAsc(courseId);
//        
//        return modules.stream()
//                .map(module -> mapModuleToDTO(module, studentId))
//                .collect(Collectors.toList());
//    }
//    
//    private StudentCourseDTO mapCourseToDTO(Course course) {
//        StudentCourseDTO dto = new StudentCourseDTO();
//        dto.setId(course.getId());
//        dto.setTitle(course.getTitle());
//        dto.setDescription(course.getDescription());
//        dto.setMrp(course.getMrp());
//        dto.setDiscount(course.getDiscount());
//        dto.setPrice(course.getPrice());
//        dto.setIsFree(course.getIsFree());
//        dto.setStatus(course.getStatus());
//        dto.setThumbnail(course.getThumbnail());
//        dto.setVideoUrl(course.getVideoUrl());
//        return dto;
//    }
//    
//    private StudentCourseModuleDTO mapModuleToDTO(CourseModule module, Long studentId) {
//        StudentCourseModuleDTO dto = new StudentCourseModuleDTO();
//        dto.setId(module.getId());
//        dto.setTitle(module.getTitle());
//        dto.setSequence(module.getSerialNumber());
//        
//        // Get contents for this module with access control
//        List<CourseChapterContent> contents = contentRepository
//                .findByModule_Course_IdOrderByModule_SequenceAscSequenceAsc(module.getId());
//        
//        
//        List<StudentContentDTO> contentDTOs = contents.stream()
//                .map(content -> mapContentToDTO(content, studentId))
//                .collect(Collectors.toList());
//        
//        dto.setContents(contentDTOs);
//        dto.setContentCount(contentDTOs.size());
//        
//        return dto;
//    }
//    
//    private StudentContentDTO mapContentToDTO(CourseChapterContent content, Long studentId) {
//        StudentContentDTO dto = new StudentContentDTO();
//        dto.setId(content.getId());
//        dto.setTitle(content.getTitle());
//        dto.setSequence(content.getSequence());
//        dto.setFileType(content.getFileType());
//        dto.setIsFree(content.isFree());
//        dto.setDurationMinutes(content.getDurationMinutes());
//        
//        // Add progress information if student ID is provided
//        if (studentId != null) {
//            ContentProgress progress = progressRepository
//                    .findByStudentIdAndContentId(studentId, content.getId())
//                    .orElse(null);
//            
//            if (progress != null) {
//                dto.setProgressPercentage(progress.getProgressPercentage());
//                dto.setCompleted(progress.getCompleted());
//                dto.setTimeSpent(progress.getTimeSpent());
//                dto.setLastAccessed(progress.getLastAccessed());
//            } else {
//                dto.setProgressPercentage(0);
//                dto.setCompleted(false);
//                dto.setTimeSpent(0);
//            }
//        }
//        
//        return dto;
//    }
//}