package com.rs.Learnin_Management_System.entity;

import com.rs.Learnin_Management_System.baseEntity.BaseEntity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User extends BaseEntity{

    private String fullname;
    private String email;
    private String password;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;


    @Enumerated(EnumType.STRING)
    private Status status;

    private String image;



 
}


