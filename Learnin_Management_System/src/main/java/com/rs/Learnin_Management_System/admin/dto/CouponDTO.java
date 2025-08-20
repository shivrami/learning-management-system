package com.rs.Learnin_Management_System.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.rs.Learnin_Management_System.admin.enums.DiscountType;
import lombok.Data;

@Data
public class CouponDTO {
    private String code;
    private DiscountType discountType;
    private BigDecimal discountAmount;
    private LocalDate expiryDate;
}
