package com.rs.Learnin_Management_System.admin.entity;

import org.hibernate.annotations.Where;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subcategory")
@Data
public class SubCategory extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String image;
    private boolean active = true;


    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

   
}