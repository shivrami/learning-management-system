package com.rs.Learnin_Management_System.student.serviceimpl;

import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import com.rs.Learnin_Management_System.student.dto.*;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;
import com.rs.Learnin_Management_System.student.entity.StudentContentProgress;
import com.rs.Learnin_Management_System.student.entity.StudentLearningActivity;
import com.rs.Learnin_Management_System.student.learning.dto.LearningStreakDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentDashboardDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentLearningStatsDto;
import com.rs.Learnin_Management_System.student.repository.StudentEnrollmentRepository;
import com.rs.Learnin_Management_System.student.repository.StudentContentProgressRepository;
import com.rs.Learnin_Management_System.student.repository.StudentLearningActivityRepository;
import com.rs.Learnin_Management_System.student.service.StudentLearningService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentLearningServiceImpl implements StudentLearningService {

    @Value("${app.file.upload-dir:uploads/modules/}")
    private String moduleUploadDir;

    private final StudentEnrollmentRepository enrollmentRepository;
    private final CourseModuleRepository moduleRepository;
    private final CourseChapterContentRepository contentRepository;
    private final StudentContentProgressRepository progressRepository;
    private final StudentLearningActivityRepository activityRepository;

    @Override
    public StudentDashboardDto getStudentDashboard(Long studentId) {
        log.debug("Getting dashboard for student: {}", studentId);

        List<StudentEnrollment> enrollments = enrollmentRepository.findAllEnrolledCoursesByStudentId(studentId);
        
        StudentDashboardDto dashboard = new StudentDashboardDto();
        dashboard.setStudentId(studentId);
        
        // Basic statistics
        dashboard.setTotalEnrolledCourses(enrollments.size());
        dashboard.setCompletedCourses((int) enrollments.stream().filter(StudentEnrollment::getIsCompleted).count());
        dashboard.setInProgressCourses(enrollments.size() - dashboard.getCompletedCourses());
        
        // Overall progress calculation
        if (!enrollments.isEmpty()) {
            double avgProgress = enrollments.stream()
                    .mapToDouble(e -> e.getProgressPercentage() != null ? e.getProgressPercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            dashboard.setOverallProgress(BigDecimal.valueOf(avgProgress).setScale(2, RoundingMode.HALF_UP).doubleValue());
        } else {
            dashboard.setOverallProgress(0.0);
        }

        // Recent courses
        List<EnrolledCourseDto> recentCourses = enrollments.stream()
                .sorted((a, b) -> b.getEnrolledAt().compareTo(a.getEnrolledAt()))
                .limit(5)
                .map(this::mapToEnrolledCourseDto)
                .collect(Collectors.toList());
        dashboard.setRecentCourses(recentCourses);

        // Learning stats
        dashboard.setLearningStats(getLearningStats(studentId));
        dashboard.setLearningStreak(getLearningStreak(studentId));

        return dashboard;
    }

    @Override
    public List<EnrolledCourseDto> getEnrolledCourses(Long studentId) {
        log.debug("Getting enrolled courses for student: {}", studentId);
        
        List<StudentEnrollment> enrollments = enrollmentRepository.findAllEnrolledCoursesByStudentId(studentId);
        
        return enrollments.stream()
                .map(this::mapToEnrolledCourseDto)
                .collect(Collectors.toList());
    }

    @Override
    public StudentCourseDetailDto getCompleteCourseDetails(Long studentId, Long courseId) {
        log.debug("Getting complete course details for student: {} and course: {}", studentId, courseId);

        // Verify enrollment and get enrollment details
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

        // Map modules with student progress
        List<CourseModuleDTO> moduleDtos = modules.stream()
                .map(module -> mapToModuleDtoWithProgress(module, studentId, true))
                .collect(Collectors.toList());
        courseDetail.setModules(moduleDtos);

        // Set enrollment info
        courseDetail.setEnrollmentInfo(mapToEnrollmentInfoDto(enrollment));

        return courseDetail;
    }

    @Override
    public CourseModuleDTO getModuleWithAllContent(Long studentId, Long courseId, Long moduleId) {
        log.debug("Getting module {} with content for student: {} and course: {}", moduleId, studentId, courseId);

        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));

        if (!module.getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Module does not belong to this course");
        }

        return mapToModuleDtoWithProgress(module, studentId, true);
    }

    @Override
    public CourseContentDTO getContentForLearning(Long studentId, Long courseId, Long contentId) {
        log.debug("Getting content {} for learning by student: {} in course: {}", contentId, studentId, courseId);

        CourseChapterContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        if (!content.getModule().getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Content does not belong to this course");
        }

        // Check if content is completed by student
        boolean isCompleted = progressRepository.existsByStudentIdAndContentIdAndCompleted(studentId, contentId, true);

        return mapToContentDtoWithProgress(content, studentId, true, isCompleted);
    }

    @Override
    @Transactional
    public Map<String, Object> markContentAsCompletedWithProgress(Long studentId, Long courseId, Long contentId) {
        log.debug("Marking content {} as completed for student: {} in course: {}", contentId, studentId, courseId);

        // Verify enrollment
        StudentEnrollment enrollment = enrollmentRepository.findCompletedPaidEnrollment(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Student is not enrolled in this course"));

        // Mark content as completed
        StudentContentProgress progress = progressRepository.findByStudentIdAndContentId(studentId, contentId)
                .orElse(new StudentContentProgress());
        
        progress.setStudentId(studentId);
        progress.setContentId(contentId);
        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        progress.setProgress(100.0);

        progressRepository.save(progress);

        // Update learning activity
        updateLastActivity(studentId, contentId);

        // Calculate new course progress
        Double newProgressPercentage = calculateCourseProgress(studentId, courseId);
        enrollment.setProgressPercentage(newProgressPercentage);
        enrollment.setProgress(newProgressPercentage.intValue());

        // Check if course is completed
        if (newProgressPercentage >= 100.0) {
            enrollment.setIsCompleted(true);
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        enrollmentRepository.save(enrollment);

        // Return progress information
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Content marked as completed successfully");
        result.put("contentId", contentId);
        result.put("courseProgress", newProgressPercentage);
        result.put("courseCompleted", newProgressPercentage >= 100.0);
        result.put("completedAt", progress.getCompletedAt());

        return result;
    }

    @Override
    public CourseProgressDto getDetailedCourseProgress(Long studentId, Long courseId) {
        log.debug("Getting detailed progress for student: {} and course: {}", studentId, courseId);

        StudentEnrollment enrollment = enrollmentRepository.findCompletedPaidEnrollment(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Student is not enrolled in this course"));

        Course course = enrollment.getCourse();
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequence(courseId);

        CourseProgressDto progressDto = new CourseProgressDto();
        progressDto.setCourseId(courseId);
        progressDto.setCourseTitle(course.getTitle());
        progressDto.setOverallProgress(enrollment.getProgressPercentage() != null ? enrollment.getProgressPercentage() : 0.0);
        progressDto.setIsCompleted(enrollment.getIsCompleted());
        progressDto.setEnrolledAt(enrollment.getEnrolledAt());
        progressDto.setCompletedAt(enrollment.getCompletedAt());

        // Calculate module-wise progress
        List<ModuleProgressDTO> moduleProgress = modules.stream()
                .map(module -> calculateModuleProgress(module, studentId))
                .collect(Collectors.toList());
        progressDto.setModuleProgress(moduleProgress);

        // Calculate overall statistics
        long totalContent = modules.stream().mapToLong(m -> contentRepository.countByModuleId(m.getId())).sum();
        long completedContent = progressRepository.countCompletedContentByStudentAndCourse(studentId, courseId);
        
        progressDto.setTotalContent((int) totalContent);
        progressDto.setCompletedContent((int) completedContent);
        progressDto.setRemainingContent((int) (totalContent - completedContent));

        return progressDto;
    }

    @Override
    public CourseContentDTO getNextAccessibleContent(Long studentId, Long courseId, Long currentContentId) {
        log.debug("Getting next content after {} for student: {} in course: {}", currentContentId, studentId, courseId);

        CourseChapterContent currentContent = contentRepository.findById(currentContentId)
                .orElseThrow(() -> new ResourceNotFoundException("Current content not found"));

        CourseModule currentModule = currentContent.getModule();

        // Try to find next content in the same module
        List<CourseChapterContent> moduleContents = contentRepository.findByModuleIdOrderBySequence(currentModule.getId());
        
        for (int i = 0; i < moduleContents.size(); i++) {
            if (moduleContents.get(i).getId().equals(currentContentId) && i < moduleContents.size() - 1) {
                CourseChapterContent nextContent = moduleContents.get(i + 1);
                boolean isCompleted = progressRepository.existsByStudentIdAndContentIdAndCompleted(studentId, nextContent.getId(), true);
                return mapToContentDtoWithProgress(nextContent, studentId, true, isCompleted);
            }
        }

        // If no more content in current module, try next module
        List<CourseModule> courseModules = moduleRepository.findByCourseIdOrderBySequence(courseId);
        
        for (int i = 0; i < courseModules.size(); i++) {
            if (courseModules.get(i).getId().equals(currentModule.getId()) && i < courseModules.size() - 1) {
                CourseModule nextModule = courseModules.get(i + 1);
                List<CourseChapterContent> nextModuleContents = contentRepository.findByModuleIdOrderBySequence(nextModule.getId());
                
                if (!nextModuleContents.isEmpty()) {
                    CourseChapterContent nextContent = nextModuleContents.get(0);
                    boolean isCompleted = progressRepository.existsByStudentIdAndContentIdAndCompleted(studentId, nextContent.getId(), true);
                    return mapToContentDtoWithProgress(nextContent, studentId, true, isCompleted);
                }
            }
        }

        return null; // No more content available
    }

    @Override
    public boolean isStudentEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    @Override
    public boolean hasModuleAccess(Long studentId, Long courseId, Long moduleId) {
        // Check if student is enrolled in the course
        if (!isStudentEnrolled(studentId, courseId)) {
            return false;
        }

        // Check if module belongs to the course
        CourseModule module = moduleRepository.findById(moduleId).orElse(null);
        return module != null && module.getCourse().getId().equals(courseId);
    }

    @Override
    public boolean hasContentAccess(Long studentId, Long courseId, Long contentId) {
        CourseChapterContent content = contentRepository.findById(contentId).orElse(null);
        
        if (content == null) {
            return false;
        }

        // Check if it's free content
        if (content.isFree()) {
            return true;
        }

        // Check if student is enrolled and content belongs to the course
        if (courseId != null && !content.getModule().getCourse().getId().equals(courseId)) {
            return false;
        }

        Long actualCourseId = courseId != null ? courseId : content.getModule().getCourse().getId();
        return isStudentEnrolled(studentId, actualCourseId);
    }

    @Override
    public boolean hasVideoAccess(Long studentId, Long contentId) {
        CourseChapterContent content = contentRepository.findById(contentId).orElse(null);
        
        if (content == null || !"video".equalsIgnoreCase(content.getFileType())) {
            return false;
        }

        return hasContentAccess(studentId, null, contentId);
    }

    @Override
    public boolean hasFileAccess(Long studentId, Long contentId) {
        CourseChapterContent content = contentRepository.findById(contentId).orElse(null);
        
        if (content == null) {
            return false;
        }

        // Allow access to non-video files (PDFs, documents, etc.)
        return hasContentAccess(studentId, null, contentId);
    }

    @Override
    public Resource getVideoResource(Long contentId) {
        return getContentResource(contentId, "video");
    }

    @Override
    public Resource getFileResource(Long contentId) {
        return getContentResource(contentId, null);
    }

    @Override
    public CourseContentDTO getContentById(Long contentId) {
        log.debug("Getting content by ID: {}", contentId);
        
        CourseChapterContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        return mapToContentDtoWithProgress(content, null, true, false);
    }
    
    @Override
    public CourseContentDTO getContentWithFileAccess(Long studentId, Long courseId, Long contentId) {
        log.debug("Getting content with file access for student: {} and content: {}", studentId, contentId);
        
        CourseChapterContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

        // Verify access
        if (courseId != null && !content.getModule().getCourse().getId().equals(courseId)) {
            throw new RuntimeException("Content does not belong to this course");
        }

        if (!hasContentAccess(studentId, courseId, contentId)) {
            throw new SecurityException("Student does not have access to this content");
        }

        // Check if content is completed by student
        boolean isCompleted = progressRepository.existsByStudentIdAndContentIdAndCompleted(studentId, contentId, true);

        // Map to DTO with progress
        CourseContentDTO dto = mapToContentDtoWithProgress(content, studentId, true, isCompleted);
        
        // Add file access information for videos and other content
        if (content.getFilePath() != null) {
            String normalizedPath = normalizeFilePath(content.getFilePath());
            
            // Set module URL for direct access through static resource mapping
            dto.setModuleUrl("/module/" + normalizedPath);
            dto.setDirectAccessAvailable(true);
            
            // Always provide API URLs as fallback
            if ("video".equalsIgnoreCase(content.getFileType())) {
                dto.setStreamUrl("/api/student/learning/stream/video/" + contentId + "?studentId=" + studentId);
            }
            dto.setPreviewUrl("/api/student/learning/preview/file/" + contentId + "?studentId=" + studentId);
            
            // For non-video files, provide download URL
            if (!"video".equalsIgnoreCase(content.getFileType())) {
                dto.setDownloadUrl("/api/student/learning/download/file/" + contentId + "?studentId=" + studentId);
            }
        }

        return dto;
    }

    @Override
    @Transactional
    public void trackLearningTime(Long studentId, Long contentId, Map<String, Object> timeData) {
        log.debug("Tracking learning time for student: {} and content: {}", studentId, contentId);

        try {
            StudentLearningActivity activity = activityRepository.findByStudentIdAndContentId(studentId, contentId)
                    .orElse(new StudentLearningActivity());

            activity.setStudentId(studentId);
            activity.setContentId(contentId);
            activity.setLastAccessedAt(LocalDateTime.now());
            
            if (timeData.containsKey("timeSpent")) {
                Integer timeSpent = (Integer) timeData.get("timeSpent");
                activity.setTimeSpentMinutes(activity.getTimeSpentMinutes() + timeSpent);
            }
            
            if (timeData.containsKey("watchTime")) {
                Integer watchTime = (Integer) timeData.get("watchTime");
                activity.setWatchTimeMinutes(activity.getWatchTimeMinutes() + watchTime);
            }

            activityRepository.save(activity);
        } catch (Exception e) {
            log.error("Error tracking learning time for student: {} and content: {}", studentId, contentId, e);
        }
    }

    @Override
    public StudentLearningStatsDto getLearningStats(Long studentId) {
        log.debug("Getting learning stats for student: {}", studentId);

        StudentLearningStatsDto stats = new StudentLearningStatsDto();
        stats.setStudentId(studentId);

        // Get total learning time from activities
        Integer totalMinutes = activityRepository.getTotalLearningTimeByStudentId(studentId);
        stats.setTotalLearningTimeMinutes(totalMinutes != null ? totalMinutes : 0);

        // Get recent activity count
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        Long recentActivities = activityRepository.countRecentActivitiesByStudentId(studentId, weekAgo);
        stats.setActivitiesThisWeek(recentActivities != null ? recentActivities.intValue() : 0);

        // Get completion stats
        Long completedContent = progressRepository.countCompletedContentByStudentId(studentId);
        stats.setTotalCompletedContent(completedContent != null ? completedContent.intValue() : 0);

        return stats;
    }

    @Override
    public List<CourseContentDTO> getRecentlyAccessedContent(Long studentId, int limit) {
        log.debug("Getting recently accessed content for student: {} with limit: {}", studentId, limit);

        List<StudentLearningActivity> activities = activityRepository.findRecentActivitiesByStudentId(studentId, limit);

        return activities.stream()
                .map(activity -> {
                    try {
                        CourseChapterContent content = contentRepository.findById(activity.getContentId()).orElse(null);
                        if (content != null) {
                            boolean isCompleted = progressRepository.existsByStudentIdAndContentIdAndCompleted(
                                    studentId, content.getId(), true);
                            return mapToContentDtoWithProgress(content, studentId, true, isCompleted);
                        }
                    } catch (Exception e) {
                        log.warn("Error mapping content for activity: {}", activity.getId(), e);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public LearningStreakDto getLearningStreak(Long studentId) {
        log.debug("Getting learning streak for student: {}", studentId);

        LearningStreakDto streak = new LearningStreakDto();
        streak.setStudentId(studentId);

        // Calculate current streak
        LocalDate today = LocalDate.now();
        LocalDate currentDate = today;
        int currentStreak = 0;

        while (currentDate != null) {
            boolean hasActivity = activityRepository.hasActivityOnDate(studentId, currentDate);
            if (hasActivity) {
                currentStreak++;
                currentDate = currentDate.minusDays(1);
            } else {
                break;
            }
        }

        streak.setCurrentStreak(currentStreak);
        streak.setLastActivityDate(activityRepository.getLastActivityDate(studentId));

        return streak;
    }

    @Override
    @Transactional
    public void updateLastActivity(Long studentId, Long contentId) {
        log.debug("Updating last activity for student: {} and content: {}", studentId, contentId);

        try {
            StudentLearningActivity activity = activityRepository.findByStudentIdAndContentId(studentId, contentId)
                    .orElse(new StudentLearningActivity());

            activity.setStudentId(studentId);
            activity.setContentId(contentId);
            activity.setLastAccessedAt(LocalDateTime.now());

            activityRepository.save(activity);
        } catch (Exception e) {
            log.error("Error updating last activity for student: {} and content: {}", studentId, contentId, e);
        }
    }

    // Private helper methods

    private String normalizeFilePath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return filePath;
        }
        
        // Remove the upload directory prefix if present
        String normalizedUploadDir = moduleUploadDir.endsWith("/") ? moduleUploadDir : moduleUploadDir + "/";
        if (filePath.startsWith(normalizedUploadDir)) {
            return filePath.substring(normalizedUploadDir.length());
        }
        
        // Remove leading slashes
        return filePath.startsWith("/") ? filePath.substring(1) : filePath;
    }

    private Resource getContentResource(Long contentId, String expectedFileType) {
        try {
            log.debug("Getting content resource for content: {}", contentId);

            CourseChapterContent content = contentRepository.findById(contentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Content not found"));

            if (expectedFileType != null && !expectedFileType.equalsIgnoreCase(content.getFileType())) {
                throw new ResourceNotFoundException("Content is not of expected type: " + expectedFileType);
            }

            String filePath = content.getFilePath();
            if (filePath == null || filePath.isEmpty()) {
                throw new ResourceNotFoundException("File path not found for content");
            }

            Path path = resolveFilePath(filePath);

            if (!Files.exists(path)) {
                throw new ResourceNotFoundException("File not found: " + path);
            }

            return new FileSystemResource(path);
        } catch (Exception e) {
            log.error("Error accessing file for content: {}", contentId, e);
            throw new RuntimeException("Error accessing file", e);
        }
    }

    private Path resolveFilePath(String filePath) {
        // Ensure the upload directory path ends with separator
        String normalizedUploadDir = moduleUploadDir.endsWith("/") ? moduleUploadDir : moduleUploadDir + "/";
        
        // If file path is absolute, use it directly
        if (filePath.startsWith("/")) {
            return Paths.get(filePath);
        }
        
        // If file path starts with upload directory, use it directly
        if (filePath.startsWith(normalizedUploadDir)) {
            return Paths.get(filePath);
        }
        
        // Otherwise, combine with upload directory
        return Paths.get(normalizedUploadDir + filePath);
    }

    private boolean fileExists(String filePath) {
        try {
            Path path = resolveFilePath(filePath);
            return Files.exists(path);
        } catch (Exception e) {
            log.warn("Error checking file existence for path: {}", filePath, e);
            return false;
        }
    }

    private Double calculateCourseProgress(Long studentId, Long courseId) {
        long totalContent = contentRepository.countByCourseId(courseId);
        long completedContent = progressRepository.countCompletedContentByStudentAndCourse(studentId, courseId);
        
        if (totalContent == 0) {
            return 0.0;
        }
        
        return (double) completedContent / totalContent * 100.0;
    }

    private ModuleProgressDTO calculateModuleProgress(CourseModule module, Long studentId) {
        ModuleProgressDTO moduleProgress = new ModuleProgressDTO();
        moduleProgress.setModuleId(module.getId());
        moduleProgress.setModuleTitle(module.getTitle());
        
        long totalContent = contentRepository.countByModuleId(module.getId());
        long completedContent = progressRepository.countCompletedContentByStudentAndModule(studentId, module.getId());
        
        moduleProgress.setTotalContent((int) totalContent);
        moduleProgress.setCompletedContent((int) completedContent);
        
        if (totalContent > 0) {
            moduleProgress.setProgressPercentage((double) completedContent / totalContent * 100.0);
        } else {
            moduleProgress.setProgressPercentage(0.0);
        }
        
        moduleProgress.setIsCompleted(completedContent == totalContent && totalContent > 0);
        
        return moduleProgress;
    }

    private EnrolledCourseDto mapToEnrolledCourseDto(StudentEnrollment enrollment) {
        Course course = enrollment.getCourse();
        EnrolledCourseDto dto = new EnrolledCourseDto();
        dto.setCourseId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnail(course.getThumbnail());
        dto.setInstructorName(course.getInstructor().getFullname());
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

    private CourseModuleDTO mapToModuleDtoWithProgress(CourseModule module, Long studentId, boolean isAccessible) {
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

        if (isAccessible && studentId != null) {
            // Calculate module progress
            long totalContent = contentRepository.countByModuleId(module.getId());
            long completedContent = progressRepository.countCompletedContentByStudentAndModule(studentId, module.getId());
            
            if (totalContent > 0) {
                dto.setProgressPercentage((double) completedContent / totalContent * 100.0);
                dto.setIsCompleted(completedContent == totalContent);
            }
        }

        if (isAccessible) {
            List<CourseChapterContent> contents = contentRepository.findByModuleIdOrderBySequence(module.getId());
            List<CourseContentDTO> contentDtos = contents.stream()
                    .map(content -> {
                        boolean isCompleted = studentId != null && 
                                progressRepository.existsByStudentIdAndContentIdAndCompleted(studentId, content.getId(), true);
                        return mapToContentDtoWithProgress(content, studentId, true, isCompleted);
                    })
                    .collect(Collectors.toList());
            dto.setContents(contentDtos);
        }

        return dto;
    }

    private CourseContentDTO mapToContentDtoWithProgress(CourseChapterContent content, Long studentId, boolean isAccessible, boolean isCompleted) {
        CourseContentDTO dto = new CourseContentDTO();
        dto.setId(content.getId());
        dto.setTitle(content.getTitle());
        dto.setSequence(content.getSequence());
        dto.setFree(content.isFree());
        dto.setDurationMinutes(content.getDurationMinutes());
        dto.setModuleId(content.getModule().getId());
        dto.setModuleTitle(content.getModule().getTitle());
        dto.setAccessible(isAccessible);
        dto.setCompleted(isCompleted);

        // Only provide file path and URLs if accessible
        if (isAccessible && content.getFilePath() != null) {
            String normalizedPath = normalizeFilePath(content.getFilePath());
            
            // Set direct access information
            dto.setFilePath(content.getFilePath());
            dto.setDirectAccessAvailable(fileExists(content.getFilePath()));
            
            if (dto.isDirectAccessAvailable()) {
                dto.setModuleUrl("/module/" + normalizedPath);
            }
        }

        // Add progress information if student ID is provided
        if (studentId != null && isAccessible) {
            StudentContentProgress progress = progressRepository.findByStudentIdAndContentId(studentId, content.getId()).orElse(null);
            if (progress != null) {
                dto.setProgress(progress.getProgress());
                dto.setLastAccessedAt(progress.getLastAccessedAt());
                dto.setCompletedAt(progress.getCompletedAt());
            }
        }

        return dto;
    }

    private EnrollmentInfoDto mapToEnrollmentInfoDto(StudentEnrollment enrollment) {
        EnrollmentInfoDto dto = new EnrollmentInfoDto();
        dto.setEnrollmentId(enrollment.getId());
        dto.setEnrolledAt(enrollment.getEnrolledAt());
        dto.setFinalAmount(enrollment.getFinalAmount());
        dto.setPaymentMethod(enrollment.getPaymentMethod());
        dto.setTransactionId(enrollment.getTransactionId());

        // Calculate total content count
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderBySequence(enrollment.getCourse().getId());
        
        int totalContent = modules.stream()
                .mapToInt(module -> contentRepository.findByModuleId(module.getId()).size())
                .sum();

        dto.setTotalContentCount(totalContent);

        // Get completed content count
        Long completedContent = progressRepository.countCompletedContentByStudentAndCourse(
                enrollment.getStudent().getId(), enrollment.getCourse().getId());
        dto.setCompletedContentCount(completedContent);

        return dto;
    }

    private String calculateTotalDuration(List<CourseModule> modules) {
        // Calculate total duration in minutes from all content
        int totalMinutes = modules.stream()
                .mapToInt(module -> {
                    List<CourseChapterContent> contents = contentRepository.findByModuleId(module.getId());
                    return contents.stream()
                            .mapToInt(content -> content.getDurationMinutes() != null ? content.getDurationMinutes() : 0)
                            .sum();
                })
                .sum();

        // Convert to hours and minutes format
        if (totalMinutes == 0) {
            return "0m";
        } else if (totalMinutes < 60) {
            return totalMinutes + "m";
        } else {
            int hours = totalMinutes / 60;
            int minutes = totalMinutes % 60;
            if (minutes == 0) {
                return hours + "h";
            } else {
                return hours + "h " + minutes + "m";
            }
        }
    }
}