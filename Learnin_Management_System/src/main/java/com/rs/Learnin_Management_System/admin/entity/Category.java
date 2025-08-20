package com.rs.Learnin_Management_System.admin.entity;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "category")
public class Category extends BaseEntity {

    @Column(nullable = true)
    private String name;

    private String image;

    private boolean active;

    @PrePersist
    public void prePersist() {
        this.active = true;
    }

	
}
