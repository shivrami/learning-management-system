package com.rs.Learnin_Management_System.student.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rs.Learnin_Management_System.admin.entity.Coupon;
import com.rs.Learnin_Management_System.admin.entity.CouponUsage;
import com.rs.Learnin_Management_System.admin.repository.CouponRepository;
import com.rs.Learnin_Management_System.admin.repository.CouponUsageRepository;
import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import com.rs.Learnin_Management_System.student.dto.CouponValidationDTO;
import com.rs.Learnin_Management_System.student.dto.CouponValidationResponseDTO;
import com.rs.Learnin_Management_System.student.service.StudentCouponService;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
class StudentCouponServiceImpl implements StudentCouponService {
    
    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    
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
    @Transactional(readOnly = true)
    public List<Coupon> getAvailableCoupons(Long studentId) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        return couponRepository.findAvailableCoupons(now);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getAvailableCouponsForCourse(Long courseId) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        return couponRepository.findAvailableCouponsForCourse(courseId, now);
    }
    
    @Override
    public CouponValidationResponseDTO applyCoupon(String couponCode, Long courseId, Long studentId, java.math.BigDecimal originalAmount) {
        CouponValidationDTO validation = new CouponValidationDTO(couponCode, courseId, originalAmount);
        CouponValidationResponseDTO result = validateCoupon(validation);
        
        if (result.getIsValid()) {
            // Mark coupon as used
            markCouponAsUsed(couponCode, studentId);
        }
        
        return result;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Boolean isCouponValidForUser(String couponCode, Long studentId) {
        try {
            Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(couponCode.toUpperCase().trim())
                    .orElse(null);
            
            if (coupon == null) {
                return false;
            }
            
            // Check if user-specific coupon
            if (coupon.getUserSpecific() != null && !coupon.getUserSpecific().isEmpty()) {
                // Parse JSON array of user IDs (simplified - in real implementation use JSON parser)
                return coupon.getUserSpecific().contains(studentId.toString());
            }
            
            return true;
        } catch (Exception e) {
            log.error("Error checking coupon validity for user: {}", studentId, e);
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Coupon getCouponByCode(String couponCode) {
        return couponRepository.findByCodeAndIsActiveTrue(couponCode.toUpperCase().trim())
                .orElse(null);
    }
    
    @Override
    public void markCouponAsUsed(String couponCode, Long studentId) {
        try {
            Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(couponCode.toUpperCase().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + couponCode));
            
            // Increment usage count
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
            
            // Create usage record
            CouponUsage usage = new CouponUsage();
            usage.setCoupon(coupon);
            usage.setUserId(studentId);
            usage.setUsedAt(java.time.LocalDateTime.now());
            couponUsageRepository.save(usage);
            
            log.info("Coupon {} marked as used by student {}", couponCode, studentId);
            
        } catch (Exception e) {
            log.error("Error marking coupon as used: {}", couponCode, e);
            throw new RuntimeException("Failed to mark coupon as used", e);
        }
    }
    
    // Private helper methods
    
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
