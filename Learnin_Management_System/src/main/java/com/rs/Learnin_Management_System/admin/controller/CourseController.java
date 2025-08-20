package com.rs.Learnin_Management_System.admin.controller;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

  
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createCourse(@Valid @ModelAttribute CourseDTO courseDTO) {
        try {
            Course createdCourse = courseService.createCourse(courseDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCourse);
        } catch (MultipartException e) {
            return handleMultipartException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to create course", e.getMessage()));
        }
    }

    // ✅ Update course (with optional new files)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateCourse(@PathVariable Long id, @Valid @ModelAttribute CourseDTO courseDTO) {
        try {
            Course updatedCourse = courseService.updateCourse(id, courseDTO);
            return ResponseEntity.ok(updatedCourse);
        } catch (MultipartException e) {
            return handleMultipartException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update course", e.getMessage()));
        }
    }

    // ✅ Update course without files (JSON only)
    @PutMapping(value = "/{id}/details", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateCourseDetails(@PathVariable Long id, @Valid @RequestBody CourseDTO courseDTO) {
        try {
            Course updatedCourse = courseService.updateCourseDetails(id, courseDTO);
            return ResponseEntity.ok(updatedCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update course details", e.getMessage()));
        }
    }

    // ✅ Soft delete course
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(createSuccessResponse("Course soft-deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to delete course", e.getMessage()));
        }
    }

    // ✅ Get all courses
    @GetMapping
    public ResponseEntity<?> getAllCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        try {
            List<Course> courses = courseService.getAllCourses(page, size, status, search);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch courses", e.getMessage()));
        }
    }

    // ✅ Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {
        try {
            Course course = courseService.getCourseById(id);
            return ResponseEntity.ok(course);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("Course not found", e.getMessage()));
        }
    }

    // ✅ Restore soft-deleted course
    @PutMapping("/restore/{id}")
    public ResponseEntity<?> restoreCourse(@PathVariable Long id) {
        try {
            Course restoredCourse = courseService.restoreCourse(id);
            return ResponseEntity.ok(restoredCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to restore course", e.getMessage()));
        }
    }

    // ✅ Publish course
    @PutMapping("/publish/{id}")
    public ResponseEntity<?> publishCourse(@PathVariable Long id) {
        try {
            Course publishedCourse = courseService.publishCourse(id);
            return ResponseEntity.ok(publishedCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to publish course", e.getMessage()));
        }
    }

    // ✅ Set course to draft
    @PutMapping("/draft/{id}")
    public ResponseEntity<?> draftCourse(@PathVariable Long id) {
        try {
            Course draftCourse = courseService.draftCourse(id);
            return ResponseEntity.ok(draftCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to set course to draft", e.getMessage()));
        }
    }

    // ✅ Activate course
    @PutMapping("/activate/{id}")
    public ResponseEntity<?> activateCourse(@PathVariable Long id) {
        try {
            Course activatedCourse = courseService.activateCourse(id);
            return ResponseEntity.ok(activatedCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to activate course", e.getMessage()));
        }
    }

    // ✅ Deactivate course
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<?> deactivateCourse(@PathVariable Long id) {
        try {
            Course deactivatedCourse = courseService.deactivateCourse(id);
            return ResponseEntity.ok(deactivatedCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to deactivate course", e.getMessage()));
        }
    }

    // ✅ Make course free
    @PutMapping("/free/{id}")
    public ResponseEntity<?> makeCourseFree(@PathVariable Long id) {
        try {
            Course freeCourse = courseService.makeCourseFree(id);
            return ResponseEntity.ok(freeCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to make course free", e.getMessage()));
        }
    }

    // ✅ Make course paid
    @PutMapping("/paid/{id}")
    public ResponseEntity<?> makeCoursePaid(@PathVariable Long id) {
        try {
            Course paidCourse = courseService.makeCoursePaid(id);
            return ResponseEntity.ok(paidCourse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to make course paid", e.getMessage()));
        }
    }

    // ✅ Upload only thumbnail
    @PostMapping(value = "/{id}/thumbnail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadThumbnail(@PathVariable Long id, @RequestParam("thumbnail") MultipartFile thumbnail) {
        try {
            Course updatedCourse = courseService.updateThumbnail(id, thumbnail);
            return ResponseEntity.ok(updatedCourse);
        } catch (MultipartException e) {
            return handleMultipartException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to upload thumbnail", e.getMessage()));
        }
    }

    // ✅ Upload only video
    @PostMapping(value = "/{id}/video", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadVideo(@PathVariable Long id, @RequestParam("video") MultipartFile video) {
        try {
            Course updatedCourse = courseService.updateVideo(id, video);
            return ResponseEntity.ok(updatedCourse);
        } catch (MultipartException e) {
            return handleMultipartException(e);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to upload video", e.getMessage()));
        }
    }

    // ✅ Get course statistics
    @GetMapping("/statistics")
    public ResponseEntity<?> getCourseStatistics() {
        try {
            Map<String, Object> stats = courseService.getCourseStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch statistics", e.getMessage()));
        }
    }

    // Exception handler for multipart issues
    private ResponseEntity<?> handleMultipartException(MultipartException e) {
        if (e instanceof MaxUploadSizeExceededException) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body(createErrorResponse("File size exceeds maximum limit", e.getMessage()));
        }
        
        if (e.getMessage().contains("FileCountLimitExceededException")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Too many files in request", 
                            "Please upload files one at a time or reduce the number of files"));
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse("File upload error", e.getMessage()));
    }

    // Helper method to create error response
    private Map<String, Object> createErrorResponse(String message, String details) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("details", details);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    // Helper method to create success response
    private Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}