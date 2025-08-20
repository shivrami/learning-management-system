package com.rs.Learnin_Management_System.student.controller;

import com.rs.Learnin_Management_System.student.dto.StudentCourseDTO;

import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.service.StudentCourseService;

import jakarta.validation.Valid;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.service.CourseChapterContentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:3000")
public class StudentCourseController {

    @Autowired
    private StudentCourseService studentCourseService;
    
    @Autowired
    private CourseChapterContentService contentService;

    // Your existing endpoints
    @GetMapping
    public ResponseEntity<List<StudentCourseDTO>> getAllAvailableCourses() {
        return ResponseEntity.ok(studentCourseService.getAllAvailableCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentCourseDTO> getCourseDetails(@PathVariable Long id) {
        StudentCourseDTO course = studentCourseService.getCourseDetails(id);
        if (course == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(course);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<StudentCourseDTO>> filterCourses(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Boolean isFree
    ) {
        return ResponseEntity.ok(studentCourseService.filterCourses(categoryName, isFree));
    }

    @GetMapping("/paginated")
    public ResponseEntity<List<StudentCourseDTO>> getPaginatedCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(studentCourseService.getCoursesPaginated(page, size));
    }

    // NEW ENDPOINTS FOR ENHANCED FUNCTIONALITY

    // Get course modules for enrolled students (needed for the learning interface)
    @GetMapping("/{id}/modules")
    public ResponseEntity<List<CourseModuleDTO>> getCourseModules(
            @PathVariable Long id, 
            Principal principal) {
        
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        try {
            List<CourseModuleDTO> modules = studentCourseService.getCourseModules(id, principal.getName());
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get module content for enrolled students
    @GetMapping("/modules/{moduleId}/content")
    public ResponseEntity<List<CourseChapterContent>> getModuleContent(
            @PathVariable Long moduleId,
            Principal principal) {
        
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        try {
            // Verify user is enrolled in the course containing this module
            boolean isEnrolled = studentCourseService.isUserEnrolledInModule(principal.getName(), moduleId);
            if (!isEnrolled) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            List<CourseChapterContent> content = contentService.getByModuleId(moduleId);
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Enroll in a course
    @PostMapping("/{id}/enroll")
    public ResponseEntity<Map<String, Object>> enrollInCourse(
            @PathVariable Long id,
            @RequestBody(required = false) @Valid EnrollmentRequestDTO enrollmentRequest,
            Principal principal) {
        
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        try {
            boolean success = studentCourseService.enrollInCourse(principal.getName(), id, enrollmentRequest);
            
            if (success) {
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Successfully enrolled in the course!",
                    "courseId", id
                    
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Enrollment failed. You may already be enrolled."
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    // Check enrollment status
    @GetMapping("/{id}/enrollment-status")
    public ResponseEntity<Map<String, Object>> getEnrollmentStatus(
            @PathVariable Long id,
            Principal principal) {
        
        if (principal == null) {
            return ResponseEntity.ok(Map.of("enrolled", false));
        }
        
        try {
            boolean isEnrolled = studentCourseService.isUserEnrolled(principal.getName(), id);
            return ResponseEntity.ok(Map.of(
                "enrolled", isEnrolled,
                "courseId", id
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("enrolled", false));
        }
    }

    // Get user's enrolled courses
    @GetMapping("/my-courses")
    public ResponseEntity<List<StudentCourseDTO>> getMyEnrolledCourses(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        try {
            List<StudentCourseDTO> courses = studentCourseService.getEnrolledCourses(principal.getName());
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Enhanced filter with more options
    @GetMapping("/filter/advanced")
    public ResponseEntity<List<StudentCourseDTO>> filterCoursesAdvanced(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Boolean isFree,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Double minRating
    ) {
        try {
            List<StudentCourseDTO> courses = studentCourseService.filterCoursesAdvanced(
                categoryName, isFree, difficulty, searchTerm, minRating);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get featured courses for homepage
    @GetMapping("/featured")
    public ResponseEntity<List<StudentCourseDTO>> getFeaturedCourses(
            @RequestParam(defaultValue = "6") int limit) {
        try {
            List<StudentCourseDTO> courses = studentCourseService.getFeaturedCourses(limit);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get course categories
    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> getCourseCategories() {
        try {
            List<Map<String, Object>> categories = studentCourseService.getCourseCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Search courses
    @GetMapping("/search")
    public ResponseEntity<List<StudentCourseDTO>> searchCourses(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            List<StudentCourseDTO> courses = studentCourseService.searchCourses(query, page, size);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get similar courses (for course detail page)
    @GetMapping("/{id}/similar")
    public ResponseEntity<List<StudentCourseDTO>> getSimilarCourses(
            @PathVariable Long id,
            @RequestParam(defaultValue = "4") int limit) {
        try {
            List<StudentCourseDTO> courses = studentCourseService.getSimilarCourses(id, limit);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get course statistics (for admin/instructor view)
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getCourseStats(@PathVariable Long id) {
        try {
            Map<String, Object> stats = studentCourseService.getCourseStats(id);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Check if user can access course content
    @GetMapping("/{id}/access-check")
    public ResponseEntity<Map<String, Object>> checkCourseAccess(
            @PathVariable Long id,
            Principal principal) {
        
        if (principal == null) {
            return ResponseEntity.ok(Map.of(
                "hasAccess", false,
                "reason", "Not authenticated"
            ));
        }
        
        try {
            Map<String, Object> accessInfo = studentCourseService.checkCourseAccess(principal.getName(), id);
            return ResponseEntity.ok(accessInfo);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "hasAccess", false,
                "reason", "Error checking access"
            ));
        }
    }
}