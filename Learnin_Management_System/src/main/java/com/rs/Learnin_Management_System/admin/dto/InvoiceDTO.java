package com.rs.Learnin_Management_System.admin.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InvoiceDTO {
    private Long enrollmentId;

    // Student
    private String studentName;
    private String studentEmail;

    // Course
    private String courseTitle;
    private BigDecimal mrp;               // 👈 Course MRP
    private BigDecimal discount;          // 👈 Coupon discount
    private BigDecimal price;             // 👈 Final price paid
    private String appliedCoupon;         // 👈 Coupon code used

    // Other
    private String paymentMethod;
    private LocalDate enrollmentDate;
    private Boolean completed;
}
