package com.rs.Learnin_Management_System.student.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.rs.Learnin_Management_System.student.dto.CouponValidationDTO;
import com.rs.Learnin_Management_System.student.dto.CouponValidationResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentProgressDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentStatsDTO;
import com.rs.Learnin_Management_System.student.dto.PopularCourseDTO;
import com.rs.Learnin_Management_System.student.dto.StudentPerformanceDTO;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface StudentEnrollmentService {

	EnrollmentResponseDTO enrollStudent(Long studentId, EnrollmentRequestDTO enrollmentRequest);

	List<StudentPerformanceDTO> getTopPerformingStudents(int limit);

	List<PopularCourseDTO> getMostPopularCourses(int limit);

	EnrollmentStatsDTO getEnrollmentStatistics();

	List<EnrollmentResponseDTO> getEnrollmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

	BigDecimal calculateCourseRevenue(Long courseId);

	BigDecimal calculateTotalRevenue();

	List<EnrollmentResponseDTO> getEnrollmentsWithCoupons();

	List<EnrollmentResponseDTO> getEnrollmentsByPaymentStatus(String paymentStatus);

	EnrollmentResponseDTO cancelEnrollment(Long enrollmentId, String reason);

	EnrollmentResponseDTO processPayment(Long enrollmentId, String transactionId);

	Long getCourseCompletionCount(Long courseId);

	Long getCourseEnrollmentCount(Long courseId);

	Boolean hasStudentAccessToCourse(Long studentId, Long courseId);

	Boolean isStudentEnrolled(Long studentId, Long courseId);

	List<EnrollmentResponseDTO> getActiveEnrollments(Long studentId);

	List<EnrollmentResponseDTO> getCompletedEnrollments(Long studentId);

	Page<EnrollmentResponseDTO> getStudentEnrollmentsWithPagination(Long studentId, Pageable pageable);

	List<EnrollmentResponseDTO> getCourseEnrollments(Long courseId);

	EnrollmentResponseDTO getEnrollmentById(Long enrollmentId);

	EnrollmentResponseDTO completeEnrollment(Long enrollmentId);

	EnrollmentResponseDTO updateProgress(Long enrollmentId, @Valid EnrollmentProgressDTO progressUpdate);

	CouponValidationResponseDTO validateCoupon(@Valid CouponValidationDTO couponValidation);

	List<EnrollmentResponseDTO> getStudentEnrollments(Long studentId);
    
   
}
