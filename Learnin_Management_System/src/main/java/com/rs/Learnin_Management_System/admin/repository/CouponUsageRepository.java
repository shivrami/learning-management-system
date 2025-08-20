package com.rs.Learnin_Management_System.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rs.Learnin_Management_System.admin.entity.Coupon;
import com.rs.Learnin_Management_System.admin.entity.CouponUsage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CouponUsage entity
 */
@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {
    
    /**
     * Find usage records by user ID
     */
    List<CouponUsage> findByUserIdOrderByUsedAtDesc(Long userId);
    
    /**
     * Find usage records by coupon
     */
    List<CouponUsage> findByCouponOrderByUsedAtDesc(Coupon coupon);
    
    /**
     * Find usage records by coupon ID
     */
    List<CouponUsage> findByCouponIdOrderByUsedAtDesc(Long couponId);
    
    /**
     * Check if a user has used a specific coupon
     */
    Optional<CouponUsage> findByUserIdAndCouponId(Long userId, Long couponId);
    
    /**
     * Check if a user has used a specific coupon (boolean result)
     */
    Boolean existsByUserIdAndCouponId(Long userId, Long couponId);
    
    /**
     * Count usage by coupon
     */
    Long countByCouponId(Long couponId);
    
    /**
     * Count usage by user
     */
    Long countByUserId(Long userId);
    
    /**
     * Find usage records by date range
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.usedAt BETWEEN :startDate AND :endDate ORDER BY cu.usedAt DESC")
    List<CouponUsage> findByUsedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find usage records for a specific course
     */
    List<CouponUsage> findByCourseIdOrderByUsedAtDesc(Long courseId);
    
    /**
     * Find usage records for a specific enrollment
     */
    Optional<CouponUsage> findByEnrollmentId(Long enrollmentId);
    
    /**
     * Calculate total savings from coupons
     */
    @Query("SELECT SUM(cu.discountAmount) FROM CouponUsage cu")
    Optional<BigDecimal> calculateTotalSavings();
    
    /**
     * Calculate total savings for a specific user
     */
    @Query("SELECT SUM(cu.discountAmount) FROM CouponUsage cu WHERE cu.userId = :userId")
    Optional<BigDecimal> calculateUserTotalSavings(@Param("userId") Long userId);
    
    /**
     * Calculate total savings from a specific coupon
     */
    @Query("SELECT SUM(cu.discountAmount) FROM CouponUsage cu WHERE cu.coupon.id = :couponId")
    Optional<BigDecimal> calculateCouponTotalSavings(@Param("couponId") Long couponId);
    
    /**
     * Find top users by coupon usage
     */
    @Query("SELECT cu.userId, COUNT(cu) as usageCount FROM CouponUsage cu " +
           "GROUP BY cu.userId ORDER BY usageCount DESC")
    List<Object[]> findTopUsersByCouponUsage(Pageable pageable);
    
    /**
     * Find most used coupons
     */
    @Query("SELECT cu.coupon, COUNT(cu) as usageCount FROM CouponUsage cu " +
           "GROUP BY cu.coupon ORDER BY usageCount DESC")
    List<Object[]> findMostUsedCoupons(Pageable pageable);
    
    /**
     * Find usage records with pagination
     */
    Page<CouponUsage> findByUserIdOrderByUsedAtDesc(Long userId, Pageable pageable);
    
    /**
     * Find recent usage records
     */
    @Query("SELECT cu FROM CouponUsage cu ORDER BY cu.usedAt DESC")
    List<CouponUsage> findRecentUsage(Pageable pageable);
    
    /**
     * Get coupon usage statistics for a date range
     */
    @Query("SELECT DATE(cu.usedAt) as usageDate, COUNT(cu) as usageCount, SUM(cu.discountAmount) as totalDiscount " +
           "FROM CouponUsage cu WHERE cu.usedAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(cu.usedAt) ORDER BY usageDate DESC")
    List<Object[]> getCouponUsageStatistics(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find usage by transaction ID
     */
    Optional<CouponUsage> findByTransactionId(String transactionId);
    
    /**
     * Delete usage records for a specific coupon (for cleanup)
     */
    void deleteByCouponId(Long couponId);
    
    /**
     * Find usage records where discount amount is greater than specified value
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.discountAmount >= :minDiscount ORDER BY cu.discountAmount DESC")
    List<CouponUsage> findByDiscountAmountGreaterThanEqual(@Param("minDiscount") BigDecimal minDiscount);
}