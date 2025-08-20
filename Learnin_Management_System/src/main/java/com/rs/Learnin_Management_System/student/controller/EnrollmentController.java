package com.rs.Learnin_Management_System.student.controller;


import com.rs.Learnin_Management_System.student.dto.CouponValidationDTO;
import com.rs.Learnin_Management_System.student.dto.CouponValidationResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentProgressDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentStatsDTO;
import com.rs.Learnin_Management_System.student.dto.PopularCourseDTO;
import com.rs.Learnin_Management_System.student.dto.StudentPerformanceDTO;
import com.rs.Learnin_Management_System.student.service.StudentEnrollmentService;
import com.rs.Learnin_Management_System.util.JwtUtil;
import com.rs.Learnin_Management_System.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Enrollment", description = "Course enrollment management APIs")
public class EnrollmentController {
    
	private final StudentEnrollmentService enrollmentService;
    private final JwtUtil jwtUtil;  // Use unified JwtUtil instead of JwtUtil
    
    @PostMapping("/enroll/{courseId}")
    @Operation(summary = "Enroll in a course", description = "Enroll a student in a specific course with payment processing")
    public ResponseEntity<?> enrollInCourse(
            @Parameter(description = "Course ID") @PathVariable Long courseId,
            @Valid @RequestBody EnrollmentRequestDTO enrollmentRequest,
            HttpServletRequest request) {
        
        try {
            // Extract student ID from JWT token
            String token = extractTokenFromRequest(request);
            Long studentId = jwtUtil.extractUserId(token);  // Now uses unified method
            
            // Set course ID from path variable
            enrollmentRequest.setCourseId(courseId);
            
            log.info("Processing enrollment request for student: {} in course: {}", studentId, courseId);
            
            EnrollmentResponseDTO enrollment = enrollmentService.enrollStudent(studentId, enrollmentRequest);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Enrollment successful",
                "data", enrollment
            ));
            
        } catch (Exception e) {
            log.error("Error processing enrollment: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/validate-coupon")
    @Operation(summary = "Validate coupon code", description = "Validate a coupon code and calculate discount")
    public ResponseEntity<?> validateCoupon(@Valid @RequestBody CouponValidationDTO couponValidation) {
        
        try {
            CouponValidationResponseDTO result = enrollmentService.validateCoupon(couponValidation);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
            ));
            
        } catch (Exception e) {
            log.error("Error validating coupon: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/enrollments")
    @Operation(summary = "Get student enrollments", description = "Get all enrollments for the authenticated student")
    public ResponseEntity<?> getMyEnrollments(HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);  
            
            List<EnrollmentResponseDTO> enrollments = enrollmentService.getCourseEnrollments(studentId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollments
            ));
            
        } catch (Exception e) {
            log.error("Error fetching enrollments: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/enrollments/paginated")
    @Operation(summary = "Get student enrollments with pagination")
    public ResponseEntity<?> getMyEnrollmentsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
           
             Long studentId = jwtUtil.extractUserId(token);  
            
            Pageable pageable = PageRequest.of(page, size);
            Page<EnrollmentResponseDTO> enrollments = enrollmentService.getStudentEnrollmentsWithPagination(studentId, pageable);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollments
            ));
            
        } catch (Exception e) {
            log.error("Error fetching paginated enrollments: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/enrollments/completed")
    @Operation(summary = "Get completed enrollments", description = "Get all completed courses for the authenticated student")
    public ResponseEntity<?> getCompletedEnrollments(HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            List<EnrollmentResponseDTO> enrollments = enrollmentService.getCompletedEnrollments(studentId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollments
            ));
            
        } catch (Exception e) {
            log.error("Error fetching completed enrollments: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/enrollments/active")
    @Operation(summary = "Get active enrollments", description = "Get all active (not completed) courses for the authenticated student")
    public ResponseEntity<?> getActiveEnrollments(HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            List<EnrollmentResponseDTO> enrollments = enrollmentService.getActiveEnrollments(studentId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollments
            ));
            
        } catch (Exception e) {
            log.error("Error fetching active enrollments: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/enrollment/{enrollmentId}")
    @Operation(summary = "Get enrollment details", description = "Get details of a specific enrollment")
    public ResponseEntity<?> getEnrollmentDetails(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId,
            HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            EnrollmentResponseDTO enrollment = enrollmentService.getEnrollmentById(enrollmentId);
            
            // Verify that the enrollment belongs to the authenticated student
            if (!enrollment.getStudentId().equals(studentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollment
            ));
            
        } catch (Exception e) {
            log.error("Error fetching enrollment details: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @PutMapping("/enrollment/{enrollmentId}/progress")
    @Operation(summary = "Update enrollment progress", description = "Update progress for a specific enrollment")
    public ResponseEntity<?> updateEnrollmentProgress(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId,
            @Valid @RequestBody EnrollmentProgressDTO progressUpdate,
            HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            // Verify ownership
            EnrollmentResponseDTO existingEnrollment = enrollmentService.getEnrollmentById(enrollmentId);
            if (!existingEnrollment.getStudentId().equals(studentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }
            
            progressUpdate.setEnrollmentId(enrollmentId);
            EnrollmentResponseDTO updatedEnrollment = enrollmentService.updateProgress(enrollmentId, progressUpdate);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Progress updated successfully",
                "data", updatedEnrollment
            ));
            
        } catch (Exception e) {
            log.error("Error updating enrollment progress: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @PutMapping("/enrollment/{enrollmentId}/complete")
    @Operation(summary = "Complete enrollment", description = "Mark an enrollment as completed")
    public ResponseEntity<?> completeEnrollment(
            @Parameter(description = "Enrollment ID") @PathVariable Long enrollmentId,
            HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            // Verify ownership
            EnrollmentResponseDTO existingEnrollment = enrollmentService.getEnrollmentById(enrollmentId);
            if (!existingEnrollment.getStudentId().equals(studentId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }
            
            EnrollmentResponseDTO completedEnrollment = enrollmentService.completeEnrollment(enrollmentId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Course completed successfully! Congratulations!",
                "data", completedEnrollment
            ));
            
        } catch (Exception e) {
            log.error("Error completing enrollment: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/course/{courseId}/access")
    @Operation(summary = "Check course access", description = "Check if student has access to a specific course")
    public ResponseEntity<?> checkCourseAccess(
            @Parameter(description = "Course ID") @PathVariable Long courseId,
            HttpServletRequest request) {
        
        try {
            String token = extractTokenFromRequest(request);
             Long studentId = jwtUtil.extractUserId(token);
            
            Boolean hasAccess = enrollmentService.hasStudentAccessToCourse(studentId, courseId);
            Boolean isEnrolled = enrollmentService.isStudentEnrolled(studentId, courseId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of(
                    "hasAccess", hasAccess,
                    "isEnrolled", isEnrolled
                )
            ));
            
        } catch (Exception e) {
            log.error("Error checking course access: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    // Admin endpoints
    @GetMapping("/admin/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all enrollments (Admin)", description = "Get all enrollments in the system")
    public ResponseEntity<?> getAllEnrollments(
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            List<EnrollmentResponseDTO> enrollments;
            
            if (paymentStatus != null) {
                enrollments = enrollmentService.getEnrollmentsByPaymentStatus(paymentStatus);
            } else if (startDate != null && endDate != null) {
                enrollments = enrollmentService.getEnrollmentsByDateRange(startDate, endDate);
            } else {
                // For admin, you might want to implement a method to get all enrollments
                enrollments = List.of(); // Placeholder
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", enrollments
            ));
            
        } catch (Exception e) {
            log.error("Error fetching admin enrollments: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/admin/enrollments/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get enrollment statistics (Admin)")
    public ResponseEntity<?> getEnrollmentStatistics() {
        
        try {
            EnrollmentStatsDTO stats = enrollmentService.getEnrollmentStatistics();
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", stats
            ));
            
        } catch (Exception e) {
            log.error("Error fetching enrollment statistics: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/admin/courses/popular")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get popular courses (Admin)")
    public ResponseEntity<?> getPopularCourses(@RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<PopularCourseDTO> popularCourses = enrollmentService.getMostPopularCourses(limit);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", popularCourses
            ));
            
        } catch (Exception e) {
            log.error("Error fetching popular courses: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/admin/students/top-performers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get top performing students (Admin)")
    public ResponseEntity<?> getTopPerformingStudents(@RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<StudentPerformanceDTO> topStudents = enrollmentService.getTopPerformingStudents(limit);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", topStudents
            ));
            
        } catch (Exception e) {
            log.error("Error fetching top performing students: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/admin/revenue/total")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get total revenue (Admin)")
    public ResponseEntity<?> getTotalRevenue() {
        
        try {
            BigDecimal totalRevenue = enrollmentService.calculateTotalRevenue();
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("totalRevenue", totalRevenue)
            ));
            
        } catch (Exception e) {
            log.error("Error calculating total revenue: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/admin/course/{courseId}/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get course revenue (Admin)")
    public ResponseEntity<?> getCourseRevenue(@Parameter(description = "Course ID") @PathVariable Long courseId) {
        
        try {
            BigDecimal courseRevenue = enrollmentService.calculateCourseRevenue(courseId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("courseRevenue", courseRevenue)
            ));
            
        } catch (Exception e) {
            log.error("Error calculating course revenue: ", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("Authorization token not found");
    }
}