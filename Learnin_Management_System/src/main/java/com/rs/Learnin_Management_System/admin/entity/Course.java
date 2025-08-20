package com.rs.Learnin_Management_System.admin.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.Where;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.enums.CourseStatus;

@Entity
@Data
public class Course extends BaseEntity{

 

    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    private BigDecimal mrp;
    private BigDecimal discount;
    private BigDecimal price;
    private String thumbnail;
    private Boolean isFree= true;
    

    @ManyToOne
    @JoinColumn(name = "subcategory_id")
    private SubCategory subcategory;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User instructor;
    
    
    @Column(name = "video_url")
    private String videoUrl;


    
    @Enumerated(EnumType.STRING)
    private CourseStatus status = CourseStatus.DRAFT;  // default value
    
    private Boolean active = true;
    
  



}
