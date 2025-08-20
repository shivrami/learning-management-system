package com.rs.Learnin_Management_System.student.controller;

import com.rs.Learnin_Management_System.student.dto.*;
import com.rs.Learnin_Management_System.student.learning.dto.LearningStreakDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentDashboardDto;
import com.rs.Learnin_Management_System.student.learning.dto.StudentLearningStatsDto;
import com.rs.Learnin_Management_System.student.service.StudentLearningService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student/learning")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class StudentLearningController {

    private final StudentLearningService learningService;

    /**
     * Get student dashboard with overview statistics
     */
    @GetMapping("/dashboard/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentDashboardDto> getStudentDashboard(@PathVariable Long studentId) {
        try {
            StudentDashboardDto dashboard = learningService.getStudentDashboard(studentId);
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            log.error("Error getting student dashboard for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get all enrolled courses for a student
     */
    @GetMapping("/courses/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<EnrolledCourseDto>> getEnrolledCourses(@PathVariable Long studentId) {
        try {
            List<EnrolledCourseDto> courses = learningService.getEnrolledCourses(studentId);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            log.error("Error getting enrolled courses for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get complete course details with modules and progress
     */
    @GetMapping("/course/{studentId}/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentCourseDetailDto> getCompleteCourseDetails(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        try {
            StudentCourseDetailDto courseDetails = learningService.getCompleteCourseDetails(studentId, courseId);
            return ResponseEntity.ok(courseDetails);
        } catch (RuntimeException e) {
            log.error("Error getting course details for student: {} and course: {}", studentId, courseId, e);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error getting course details for student: {} and course: {}", studentId, courseId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get module with all content
     */
    @GetMapping("/module/{studentId}/{courseId}/{moduleId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseModuleDTO> getModuleWithAllContent(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long moduleId) {
        try {
            // Check access first
            if (!learningService.hasModuleAccess(studentId, courseId, moduleId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            CourseModuleDTO module = learningService.getModuleWithAllContent(studentId, courseId, moduleId);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            log.error("Error getting module for student: {} course: {} module: {}", studentId, courseId, moduleId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get content for learning with access validation
     */
    @GetMapping("/content/{studentId}/{courseId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseContentDTO> getContentForLearning(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long contentId) {
        try {
            // Check access first
            if (!learningService.hasContentAccess(studentId, courseId, contentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            CourseContentDTO content = learningService.getContentForLearning(studentId, courseId, contentId);
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            log.error("Error getting content for student: {} course: {} content: {}", studentId, courseId, contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get content with file access URLs
     */
    @GetMapping("/content-access/{studentId}/{courseId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseContentDTO> getContentWithFileAccess(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long contentId) {
        try {
            CourseContentDTO content = learningService.getContentWithFileAccess(studentId, courseId, contentId);
            return ResponseEntity.ok(content);
        } catch (SecurityException e) {
            log.warn("Access denied for student: {} content: {}", studentId, contentId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error getting content access for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Mark content as completed
     */
    @PostMapping("/complete/{studentId}/{courseId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> markContentAsCompleted(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long contentId) {
        try {
            Map<String, Object> result = learningService.markContentAsCompletedWithProgress(studentId, courseId, contentId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            log.error("Error marking content as completed for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error marking content as completed for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get detailed course progress
     */
    @GetMapping("/progress/{studentId}/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseProgressDto> getDetailedCourseProgress(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        try {
            CourseProgressDto progress = learningService.getDetailedCourseProgress(studentId, courseId);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            log.error("Error getting course progress for student: {} course: {}", studentId, courseId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get next accessible content
     */
    @GetMapping("/next-content/{studentId}/{courseId}/{currentContentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseContentDTO> getNextAccessibleContent(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long currentContentId) {
        try {
            CourseContentDTO nextContent = learningService.getNextAccessibleContent(studentId, courseId, currentContentId);
            if (nextContent != null) {
                return ResponseEntity.ok(nextContent);
            } else {
                return ResponseEntity.noContent().build();
            }
        } catch (Exception e) {
            log.error("Error getting next content for student: {} course: {} current: {}", studentId, courseId, currentContentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Stream video content
     */
    @GetMapping("/stream/video/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Resource> streamVideo(
            @PathVariable Long contentId,
            @RequestParam Long studentId) {
        try {
            // Check video access
            if (!learningService.hasVideoAccess(studentId, contentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Resource resource = learningService.getVideoResource(contentId);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("video/mp4"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(resource);
        } catch (Exception e) {
            log.error("Error streaming video for content: {} student: {}", contentId, studentId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Preview file content
     */
    @GetMapping("/preview/file/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Resource> previewFile(
            @PathVariable Long contentId,
            @RequestParam Long studentId) {
        try {
            // Check file access
            if (!learningService.hasFileAccess(studentId, contentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Resource resource = learningService.getFileResource(contentId);
            CourseContentDTO content = learningService.getContentById(contentId);
            
            // Determine content type based on file extension
            String contentType = determineContentType(resource.getFilename());
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + content.getTitle() + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(resource);
        } catch (Exception e) {
            log.error("Error previewing file for content: {} student: {}", contentId, studentId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Download file content
     */
    @GetMapping("/download/file/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long contentId,
            @RequestParam Long studentId) {
        try {
            // Check file access
            if (!learningService.hasFileAccess(studentId, contentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Resource resource = learningService.getFileResource(contentId);
            CourseContentDTO content = learningService.getContentById(contentId);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + content.getTitle() + "\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("Error downloading file for content: {} student: {}", contentId, studentId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Track learning time
     */
    @PostMapping("/track-time/{studentId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, String>> trackLearningTime(
            @PathVariable Long studentId,
            @PathVariable Long contentId,
            @RequestBody Map<String, Object> timeData) {
        try {
            learningService.trackLearningTime(studentId, contentId, timeData);
            return ResponseEntity.ok(Map.of("message", "Learning time tracked successfully"));
        } catch (Exception e) {
            log.error("Error tracking learning time for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.ok(Map.of("message", "Learning time tracking failed, but continuing"));
        }
    }

    /**
     * Get learning statistics
     */
    @GetMapping("/stats/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentLearningStatsDto> getLearningStats(@PathVariable Long studentId) {
        try {
            StudentLearningStatsDto stats = learningService.getLearningStats(studentId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Error getting learning stats for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get recently accessed content
     */
    @GetMapping("/recent/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<CourseContentDTO>> getRecentlyAccessedContent(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<CourseContentDTO> recentContent = learningService.getRecentlyAccessedContent(studentId, limit);
            return ResponseEntity.ok(recentContent);
        } catch (Exception e) {
            log.error("Error getting recent content for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get learning streak
     */
    @GetMapping("/streak/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LearningStreakDto> getLearningStreak(@PathVariable Long studentId) {
        try {
            LearningStreakDto streak = learningService.getLearningStreak(studentId);
            return ResponseEntity.ok(streak);
        } catch (Exception e) {
            log.error("Error getting learning streak for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Check enrollment status
     */
    @GetMapping("/enrollment-check/{studentId}/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Boolean>> checkEnrollmentStatus(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        try {
            boolean isEnrolled = learningService.isStudentEnrolled(studentId, courseId);
            return ResponseEntity.ok(Map.of("enrolled", isEnrolled));
        } catch (Exception e) {
            log.error("Error checking enrollment for student: {} course: {}", studentId, courseId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Check content access
     */
    @GetMapping("/access-check/{studentId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Boolean>> checkContentAccess(
            @PathVariable Long studentId,
            @PathVariable Long contentId,
            @RequestParam(required = false) Long courseId) {
        try {
            boolean hasAccess = learningService.hasContentAccess(studentId, courseId, contentId);
            return ResponseEntity.ok(Map.of("hasAccess", hasAccess));
        } catch (Exception e) {
            log.error("Error checking content access for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update last activity
     */
    @PostMapping("/activity/{studentId}/{contentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, String>> updateLastActivity(
            @PathVariable Long studentId,
            @PathVariable Long contentId) {
        try {
            learningService.updateLastActivity(studentId, contentId);
            return ResponseEntity.ok(Map.of("message", "Activity updated successfully"));
        } catch (Exception e) {
            log.error("Error updating activity for student: {} content: {}", studentId, contentId, e);
            return ResponseEntity.ok(Map.of("message", "Activity update failed, but continuing"));
        }
    }

    // Helper method to determine content type
    private String determineContentType(String filename) {
        if (filename == null) {
            return "application/octet-stream";
        }
        
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        
        switch (extension) {
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt":
                return "application/vnd.ms-powerpoint";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt":
                return "text/plain";
            case "html":
                return "text/html";
            case "css":
                return "text/css";
            case "js":
                return "application/javascript";
            case "json":
                return "application/json";
            case "xml":
                return "application/xml";
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "svg":
                return "image/svg+xml";
            case "mp4":
                return "video/mp4";
            case "webm":
                return "video/webm";
            case "ogg":
                return "video/ogg";
            case "avi":
                return "video/x-msvideo";
            case "mov":
                return "video/quicktime";
            case "mp3":
                return "audio/mpeg";
            case "wav":
                return "audio/wav";
            case "oggg":
                return "audio/ogg";
            default:
                return "application/octet-stream";
        }
    }
}