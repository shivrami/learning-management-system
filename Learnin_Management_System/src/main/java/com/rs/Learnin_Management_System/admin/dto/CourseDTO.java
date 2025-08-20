package com.rs.Learnin_Management_System.admin.dto;

import com.rs.Learnin_Management_System.enums.CourseStatus;
import com.rs.Learnin_Management_System.validation.ValidImageFile;
import com.rs.Learnin_Management_System.validation.ValidVideoFile;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Getter
@Setter
public class CourseDTO {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    @NotNull(message = "MRP is required")
    @DecimalMin(value = "0.01", message = "MRP must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "MRP must have at most 10 integer digits and 2 decimal places")
    private BigDecimal mrp;
    
    @DecimalMin(value = "0.0", message = "Discount must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Discount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal discount;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal price;
    
    @ValidImageFile
    private MultipartFile thumbnail;
    
    @NotNull(message = "Free course flag is required")
    private Boolean isFree;
    
    @NotNull(message = "Subcategory ID is required")
    @Positive(message = "Subcategory ID must be positive")
    private Long subcategoryId;
    
    // Fixed: Changed from @ValidImageFile to @ValidVideoFile for video field
    @ValidVideoFile
    private MultipartFile video;
    
    private CourseStatus status = CourseStatus.DRAFT; // Default value
    
    @NotNull(message = "Instructor ID is required")
    @Positive(message = "Instructor ID must be positive")
    private Long userId;
    
    
    public boolean isFreeCourse() {
        return Boolean.TRUE.equals(isFree);
    }

    public BigDecimal getFinalPrice() {
        if (isFreeCourse()) {
            return BigDecimal.ZERO;
        }
        
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            return price.subtract(discount);
        }
        
        return price;
    }

    @AssertTrue(message = "For paid courses, price must be less than or equal to MRP")
    public boolean isPriceValid() {
        if (isFreeCourse()) {
            return true;
        }
        
        if (mrp == null || price == null) {
            return true; 
        }
        
        return price.compareTo(mrp) <= 0;
    }
    
    @AssertTrue(message = "Discount cannot be greater than the difference between MRP and price")
    public boolean isDiscountValid() {
        if (isFreeCourse() || discount == null) {
            return true;
        }
        
        if (mrp == null || price == null) {
            return true;
        }
        
        BigDecimal maxDiscount = mrp.subtract(price);
        return discount.compareTo(maxDiscount) <= 0;
    }
}