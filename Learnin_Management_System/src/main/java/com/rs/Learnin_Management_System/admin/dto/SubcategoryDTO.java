package com.rs.Learnin_Management_System.admin.dto;

import org.springframework.web.multipart.MultipartFile;

import com.rs.Learnin_Management_System.admin.entity.Category;

import lombok.Data;

@Data
public class SubcategoryDTO {
	 private String name;

	    private MultipartFile image;

	    private Category categoryId; 

   
}
