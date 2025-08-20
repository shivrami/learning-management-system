package com.rs.Learnin_Management_System.admin.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rs.Learnin_Management_System.admin.entity.Coupon;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Coupon entity
 */
@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    
    /**
     * Find coupon by code and active status
     */
    Optional<Coupon> findByCodeAndIsActiveTrue(String code);
    
    /**
     * Find all active coupons
     */
    List<Coupon> findByIsActiveTrueOrderByCreatedAtDesc();
    
    /**
     * Find coupons that are currently valid (not expired and active)
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.validFrom <= :now AND c.validUntil >= :now")
    List<Coupon> findAvailableCoupons(@Param("now") LocalDateTime now);
    
    /**
     * Find available coupons for a specific course
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.validFrom <= :now AND c.validUntil >= :now " +
           "AND (c.applicableCourses IS NULL OR c.applicableCourses LIKE CONCAT('%', :courseId, '%'))")
    List<Coupon> findAvailableCouponsForCourse(@Param("courseId") Long courseId, @Param("now") LocalDateTime now);
    
    /**
     * Find coupons by discount type
     */
    List<Coupon> findByDiscountTypeAndIsActiveTrueOrderByCreatedAtDesc(Coupon.DiscountType discountType);
    
    /**
     * Find coupons that are about to expire
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.validUntil BETWEEN :now AND :expiryDate")
    List<Coupon> findCouponsExpiringBetween(@Param("now") LocalDateTime now, @Param("expiryDate") LocalDateTime expiryDate);
    
    /**
     * Find coupons by usage status
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND " +
           "(c.usageLimit IS NULL OR c.usedCount < c.usageLimit)")
    List<Coupon> findCouponsWithAvailableUsage();
    
    /**
     * Find coupons that have reached their usage limit
     */
    @Query("SELECT c FROM Coupon c WHERE c.usageLimit IS NOT NULL AND c.usedCount >= c.usageLimit")
    List<Coupon> findCouponsWithUsageLimitReached();
    
    /**
     * Find coupons created by a specific user (admin)
     */
    List<Coupon> findByCreatedByOrderByCreatedAtDesc(Long createdBy);
    
    /**
     * Find coupons with pagination
     */
    Page<Coupon> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Count total active coupons
     */
    Long countByIsActiveTrue();
    
    /**
     * Count used coupons (where used count > 0)
     */
    @Query("SELECT COUNT(c) FROM Coupon c WHERE c.usedCount > 0")
    Long countUsedCoupons();
    
    /**
     * Find coupons by code pattern (for search functionality)
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND UPPER(c.code) LIKE UPPER(CONCAT('%', :pattern, '%'))")
    List<Coupon> findByCodeContainingIgnoreCase(@Param("pattern") String pattern);
    
    /**
     * Check if coupon code exists
     */
    Boolean existsByCodeIgnoreCase(String code);
}