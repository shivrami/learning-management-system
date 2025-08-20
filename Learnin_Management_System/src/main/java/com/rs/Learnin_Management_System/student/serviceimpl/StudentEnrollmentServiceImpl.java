package com.rs.Learnin_Management_System.student.serviceimpl;


import com.rs.Learnin_Management_System.admin.entity.Coupon;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.repository.CouponRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.entity.*;
import com.rs.Learnin_Management_System.repository.*;
import com.rs.Learnin_Management_System.student.dto.CouponValidationDTO;
import com.rs.Learnin_Management_System.student.dto.CouponValidationResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentProgressDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentResponseDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentStatsDTO;
import com.rs.Learnin_Management_System.student.dto.PopularCourseDTO;
import com.rs.Learnin_Management_System.student.dto.StudentPerformanceDTO;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;
import com.rs.Learnin_Management_System.student.repository.StudentEnrollmentRepository;
import com.rs.Learnin_Management_System.student.service.StudentCouponService;
import com.rs.Learnin_Management_System.student.service.StudentEnrollmentService;
import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentEnrollmentServiceImpl implements StudentEnrollmentService {
    
    private final StudentEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final StudentCouponService couponService;
    private final CouponRepository couponRepository; 
    
    @Override
    public EnrollmentResponseDTO enrollStudent(Long studentId, EnrollmentRequestDTO enrollmentRequest) {
        log.info("Processing enrollment for student: {} in course: {}", studentId, enrollmentRequest.getCourseId());
        
        // Validate student
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        // Validate course
        Course course = courseRepository.findById(enrollmentRequest.getCourseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + enrollmentRequest.getCourseId()));
        
        // Check if student is already enrolled
        if (enrollmentRepository.findByStudentAndCourse(student, course).isPresent()) {
            throw new ResourceNotFoundException("Student is already enrolled in this course");
        }
        
        // Create enrollment
        StudentEnrollment enrollment = new StudentEnrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setPaymentMethod(enrollmentRequest.getPaymentMethod());
        //enrollment.setOriginalPrice(enrollmentRequest.getOriginalPrice());
        enrollment.setFinalAmount(enrollmentRequest.getAmount());
        enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.PENDING);
        enrollment.setTransactionId(generateTransactionId());
        
        // Apply coupon if provided
        if (enrollmentRequest.getCouponCode() != null && !enrollmentRequest.getCouponCode().trim().isEmpty()) {
            CouponValidationDTO couponValidation = new CouponValidationDTO(
                enrollmentRequest.getCouponCode(),
                course.getId(),
                enrollmentRequest.getAmount()
            );
            
            CouponValidationResponseDTO couponResult = validateCoupon(couponValidation);
            if (couponResult.getIsValid()) {
                enrollment.setCouponCode(enrollmentRequest.getCouponCode());
                enrollment.setDiscountAmount(couponResult.getDiscountAmount());
                enrollment.setFinalAmount(couponResult.getFinalAmount());
            } else {
                log.warn("Invalid coupon code provided: {}", enrollmentRequest.getCouponCode());
                // You might want to throw an exception or just ignore the invalid coupon
            }
        }
        
        // Save enrollment
        enrollment = enrollmentRepository.save(enrollment);
        
        // Process payment (simulate payment processing)
        processPaymentSimulation(enrollment, enrollmentRequest);
        
        log.info("Enrollment created successfully with id: {}", enrollment.getId());
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponseDTO validateCoupon(CouponValidationDTO couponValidation) {
        log.info("Validating coupon: {} for course: {} with amount: {}", 
                couponValidation.getCouponCode(), 
                couponValidation.getCourseId(), 
                couponValidation.getOriginalAmount());
        
        String couponCode = couponValidation.getCouponCode().toUpperCase().trim();
        java.math.BigDecimal originalAmount = couponValidation.getOriginalAmount();
        Long courseId = couponValidation.getCourseId();
        
        CouponValidationResponseDTO response = new CouponValidationResponseDTO();
        response.setIsValid(false);
        response.setMessage("Invalid coupon code");
        response.setDiscountAmount(java.math.BigDecimal.ZERO);
        response.setFinalAmount(originalAmount);
        
        try {
            // Find coupon by code
            Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(couponCode)
                    .orElse(null);
            
            if (coupon == null) {
                response.setMessage("Coupon code not found or inactive");
                return response;
            }
            
            // Check if coupon is expired
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
                response.setMessage("Coupon has expired or not yet valid");
                return response;
            }
            
            // Check usage limit
            if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
                response.setMessage("Coupon usage limit reached");
                return response;
            }
            
            // Check minimum amount
            if (coupon.getMinimumAmount() != null && originalAmount.compareTo(coupon.getMinimumAmount()) < 0) {
                response.setMessage("Minimum purchase amount not met for this coupon");
                return response;
            }
            
            // Check course applicability
            if (!isCouponApplicableForCourse(coupon, courseId)) {
                response.setMessage("Coupon not applicable for this course");
                return response;
            }
            
            // Calculate discount
            java.math.BigDecimal discountAmount = calculateDiscount(coupon, originalAmount);
            java.math.BigDecimal finalAmount = originalAmount.subtract(discountAmount);
            
            // Ensure final amount is not negative
            if (finalAmount.compareTo(java.math.BigDecimal.ZERO) < 0) {
                finalAmount = java.math.BigDecimal.ZERO;
            }
            
            // Build successful response
            response.setIsValid(true);
            response.setMessage("Coupon applied successfully");
            response.setDiscountAmount(discountAmount);
            response.setFinalAmount(finalAmount);
            response.setCouponType(coupon.getDiscountType().name());
            response.setDiscountValue(coupon.getDiscountValue());
            
            log.info("Coupon validation successful: {} - Discount: {}", couponCode, discountAmount);
            
        } catch (Exception e) {
            log.error("Error validating coupon: {}", couponCode, e);
            response.setMessage("Error validating coupon");
        }
        
        return response;
    }
    
    
    
    @Override
    public EnrollmentResponseDTO updateProgress(Long enrollmentId, EnrollmentProgressDTO progressUpdate) {
    	StudentEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setProgress(progressUpdate.getProgress());
        
        if (progressUpdate.getIsCompleted() != null && progressUpdate.getIsCompleted()) {
            enrollment.setIsCompleted(true);
            enrollment.setCompletedAt(LocalDateTime.now());
        }
        
        enrollment = enrollmentRepository.save(enrollment);
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    public EnrollmentResponseDTO completeEnrollment(Long enrollmentId) {
    	StudentEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setIsCompleted(true);
        enrollment.setProgress(100);
        enrollment.setCompletedAt(LocalDateTime.now());
        
        enrollment = enrollmentRepository.save(enrollment);
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponseDTO getEnrollmentById(Long enrollmentId) {
    	StudentEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getStudentEnrollments(Long studentId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        List<StudentEnrollment> enrollments = enrollmentRepository.findByStudentOrderByEnrolledAtDesc(student);
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getCourseEnrollments(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        
        List<StudentEnrollment> enrollments = enrollmentRepository.findByCourseOrderByEnrolledAtDesc(course);
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<EnrollmentResponseDTO> getStudentEnrollmentsWithPagination(Long studentId, Pageable pageable) {
        Page<StudentEnrollment> enrollments = enrollmentRepository.findByStudentIdWithPagination(studentId, pageable);
        return enrollments.map(this::convertToResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getCompletedEnrollments(Long studentId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        List<StudentEnrollment> enrollments = enrollmentRepository.findByStudentAndIsCompletedTrueOrderByCompletedAtDesc(student);
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getActiveEnrollments(Long studentId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        List<StudentEnrollment> enrollments = enrollmentRepository.findByStudentAndIsCompletedFalseOrderByEnrolledAtDesc(student);
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Boolean isStudentEnrolled(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        
        return enrollmentRepository.findByStudentAndCourse(student, course).isPresent();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Boolean hasStudentAccessToCourse(Long studentId, Long courseId) {
        return enrollmentRepository.hasStudentAccessToCourse(studentId, courseId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getCourseEnrollmentCount(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        
        return enrollmentRepository.countByCourse(course);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getCourseCompletionCount(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        
        return enrollmentRepository.countByCourseAndIsCompletedTrue(course);
    }
    
    @Override
    public EnrollmentResponseDTO processPayment(Long enrollmentId, String transactionId) {
    	StudentEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.COMPLETED);
        enrollment.setTransactionId(transactionId);
        
        enrollment = enrollmentRepository.save(enrollment);
        log.info("Payment processed successfully for enrollment: {}", enrollmentId);
        
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    public EnrollmentResponseDTO cancelEnrollment(Long enrollmentId, String reason) {
    	StudentEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        if (enrollment.getPaymentStatus() == StudentEnrollment.PaymentStatus.COMPLETED) {
            enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.REFUNDED);
        } else {
            enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.FAILED);
        }
        
        enrollment = enrollmentRepository.save(enrollment);
        log.info("Enrollment cancelled: {} with reason: {}", enrollmentId, reason);
        
        return convertToResponseDTO(enrollment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getEnrollmentsByPaymentStatus(String paymentStatus) {
    	StudentEnrollment.PaymentStatus status = StudentEnrollment.PaymentStatus.valueOf(paymentStatus.toUpperCase());
        List<StudentEnrollment> enrollments = enrollmentRepository.findByPaymentStatusOrderByEnrolledAtDesc(status);
        
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getEnrollmentsWithCoupons() {
        List<StudentEnrollment> enrollments = enrollmentRepository.findByCouponCodeIsNotNullOrderByEnrolledAtDesc();
        
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalRevenue() {
        return enrollmentRepository.calculateTotalRevenue().orElse(BigDecimal.ZERO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateCourseRevenue(Long courseId) {
        return enrollmentRepository.calculateCourseRevenue(courseId).orElse(BigDecimal.ZERO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getEnrollmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<StudentEnrollment> enrollments = enrollmentRepository.findByEnrollmentDateRange(startDate, endDate);
        
        return enrollments.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public EnrollmentStatsDTO getEnrollmentStatistics() {
        List<StudentEnrollment> allEnrollments = enrollmentRepository.findAll();
        
        long totalEnrollments = allEnrollments.size();
        long completedEnrollments = allEnrollments.stream()
            .mapToLong(e -> e.getIsCompleted() ? 1 : 0)
            .sum();
        long activeEnrollments = totalEnrollments - completedEnrollments;
        
        BigDecimal totalRevenue = calculateTotalRevenue();
        double completionRate = totalEnrollments > 0 ? 
            (double) completedEnrollments / totalEnrollments * 100 : 0.0;
        
        return new EnrollmentStatsDTO(
            totalEnrollments,
            completedEnrollments,
            activeEnrollments,
            totalRevenue,
            completionRate
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PopularCourseDTO> getMostPopularCourses(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = enrollmentRepository.findMostPopularCourses(pageable);
        
        return results.stream()
            .map(row -> {
                Course course = (Course) row[0];
                Long enrollmentCount = (Long) row[1];
                return new PopularCourseDTO(course.getId(), course.getTitle(), enrollmentCount);
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<StudentPerformanceDTO> getTopPerformingStudents(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = enrollmentRepository.findTopPerformingStudents(pageable);
        
        return results.stream()
            .map(row -> {
                User student = (User) row[0];
                Long totalEnrollments = (Long) row[1];
                Long completedEnrollments = (Long) row[2];
                Double completionRate = completedEnrollments.doubleValue() / totalEnrollments.doubleValue() * 100;
                
                return new StudentPerformanceDTO(
                    student.getId(),
                    student.getFullname(),
                    totalEnrollments,
                    completedEnrollments,
                    completionRate
                );
            })
            .collect(Collectors.toList());
    }
    
    // Private helper methods
    
    private void processPaymentSimulation(StudentEnrollment enrollment, EnrollmentRequestDTO request) {
        // Simulate payment processing
        // In a real application, this would integrate with payment gateways like Razorpay, Stripe, etc.
        
        try {
            // Simulate payment processing delay
            Thread.sleep(1000);
            
            // For demo purposes, assume payment is successful
            enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.COMPLETED);
            enrollmentRepository.save(enrollment);
            
            log.info("Payment simulation completed for enrollment: {}", enrollment.getId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.FAILED);
            enrollmentRepository.save(enrollment);
            throw new RuntimeException("Payment processing failed", e);
        }
    }
    
    private String generateTransactionId() {
        return "TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    private EnrollmentResponseDTO convertToResponseDTO(StudentEnrollment enrollment) {
        EnrollmentResponseDTO responseDTO = new EnrollmentResponseDTO();
        
        responseDTO.setId(enrollment.getId());
        responseDTO.setStudentId(enrollment.getStudent().getId());
        responseDTO.setStudentName(enrollment.getStudent().getFullname());
        responseDTO.setCourseId(enrollment.getCourse().getId());
        responseDTO.setCourseTitle(enrollment.getCourse().getTitle());
        responseDTO.setPaymentMethod(enrollment.getPaymentMethod());
        responseDTO.setIsCompleted(enrollment.getIsCompleted());
        responseDTO.setCouponCode(enrollment.getCouponCode());
        //responseDTO.setOriginalPrice(enrollment.getOriginalPrice());
        responseDTO.setDiscountAmount(enrollment.getDiscountAmount());
        responseDTO.setFinalAmount(enrollment.getFinalAmount());
        responseDTO.setPaymentStatus(enrollment.getPaymentStatus());
        responseDTO.setTransactionId(enrollment.getTransactionId());
        responseDTO.setProgress(enrollment.getProgress());
        responseDTO.setEnrolledAt(enrollment.getEnrolledAt());
        responseDTO.setCompletedAt(enrollment.getCompletedAt());
        
        return responseDTO;
    }
    
    
    private boolean isCouponApplicableForCourse(Coupon coupon, Long courseId) {
        if (coupon.getApplicableCourses() == null || coupon.getApplicableCourses().isEmpty()) {
            return true; // Applicable to all courses
        }
        
        // Parse JSON array of course IDs (simplified - in real implementation use JSON parser)
        return coupon.getApplicableCourses().contains(courseId.toString());
    }
    
    private java.math.BigDecimal calculateDiscount(Coupon coupon, java.math.BigDecimal originalAmount) {
        java.math.BigDecimal discountAmount = java.math.BigDecimal.ZERO;
        
        switch (coupon.getDiscountType()) {
            case PERCENTAGE:
                discountAmount = originalAmount.multiply(coupon.getDiscountValue())
                        .divide(java.math.BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                break;
                
            case FIXED_AMOUNT:
                discountAmount = coupon.getDiscountValue();
                break;
        }
        
        // Apply maximum discount limit if set
        if (coupon.getMaximumDiscount() != null && discountAmount.compareTo(coupon.getMaximumDiscount()) > 0) {
            discountAmount = coupon.getMaximumDiscount();
        }
        
        // Ensure discount doesn't exceed original amount
        if (discountAmount.compareTo(originalAmount) > 0) {
            discountAmount = originalAmount;
        }
        
        return discountAmount;
    }
}