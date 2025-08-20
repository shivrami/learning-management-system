package com.rs.Learnin_Management_System.admin.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Coupon entity for discount management
 */
@Entity
@Table(name = "coupons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "code", unique = true, nullable = false, length = 50)
    private String code;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "discount_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DiscountType discountType;
    
    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;
    
    @Column(name = "minimum_amount", precision = 10, scale = 2)
    private BigDecimal minimumAmount;
    
    @Column(name = "maximum_discount", precision = 10, scale = 2)
    private BigDecimal maximumDiscount;
    
    @Column(name = "usage_limit")
    private Integer usageLimit;
    
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;
    
    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;
    
    @Column(name = "valid_until", nullable = false)
    private LocalDateTime validUntil;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "applicable_courses", columnDefinition = "TEXT")
    private String applicableCourses; // JSON string of course IDs, null means all courses
    
    @Column(name = "user_specific", columnDefinition = "TEXT")
    private String userSpecific; // JSON string of user IDs, null means all users
    
    @Column(name = "created_by")
    private Long createdBy;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Discount type enumeration
     */
    public enum DiscountType {
        PERCENTAGE,
        FIXED_AMOUNT
    }
    
    // Helper methods
    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now();
        return now.isBefore(validFrom) || now.isAfter(validUntil);
    }
    
    public boolean isUsageLimitReached() {
        return usageLimit != null && usedCount >= usageLimit;
    }
    
    public boolean isValidForAmount(BigDecimal amount) {
        return minimumAmount == null || amount.compareTo(minimumAmount) >= 0;
    }
}