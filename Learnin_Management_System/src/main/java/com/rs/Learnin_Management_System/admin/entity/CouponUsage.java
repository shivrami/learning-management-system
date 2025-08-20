package com.rs.Learnin_Management_System.admin.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupon_usage")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponUsage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    private Coupon coupon;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "course_id")
    private Long courseId;
    
    @Column(name = "enrollment_id")
    private Long enrollmentId;
    
    @Column(name = "original_amount", precision = 10, scale = 2)
    private BigDecimal originalAmount;
    
    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
    
    @Column(name = "final_amount", precision = 10, scale = 2)
    private BigDecimal finalAmount;
    
    @CreationTimestamp
    @Column(name = "used_at", nullable = false)
    private LocalDateTime usedAt;
    
    @Column(name = "transaction_id")
    private String transactionId;
    
    public CouponUsage(Coupon coupon, Long userId, Long courseId, Long enrollmentId, 
                      BigDecimal originalAmount, BigDecimal discountAmount, BigDecimal finalAmount) {
        this.coupon = coupon;
        this.userId = userId;
        this.courseId = courseId;
        this.enrollmentId = enrollmentId;
        this.originalAmount = originalAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
    }
}