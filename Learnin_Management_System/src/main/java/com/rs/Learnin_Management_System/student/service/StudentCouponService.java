package com.rs.Learnin_Management_System.student.service;

import com.rs.Learnin_Management_System.admin.entity.Coupon;
import com.rs.Learnin_Management_System.student.dto.CouponValidationDTO;
import com.rs.Learnin_Management_System.student.dto.CouponValidationResponseDTO;

import java.util.List;

/**
 * Service interface for student coupon operations
 */
public interface StudentCouponService {
    
    /**
     * Validate coupon code for a specific course and amount
     */
    CouponValidationResponseDTO validateCoupon(CouponValidationDTO couponValidation);
    
    /**
     * Get available coupons for a student
     */
    List<Coupon> getAvailableCoupons(Long studentId);
    
    /**
     * Get available coupons for a specific course
     */
    List<Coupon> getAvailableCouponsForCourse(Long courseId);
    
    /**
     * Apply coupon and get discount details
     */
    CouponValidationResponseDTO applyCoupon(String couponCode, Long courseId, Long studentId, java.math.BigDecimal originalAmount);
    
    /**
     * Check if coupon is valid for specific user
     */
    Boolean isCouponValidForUser(String couponCode, Long studentId);
    
    /**
     * Get coupon by code
     */
    Coupon getCouponByCode(String couponCode);
    
    /**
     * Mark coupon as used
     */
    void markCouponAsUsed(String couponCode, Long studentId);
}
