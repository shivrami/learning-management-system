package com.rs.Learnin_Management_System.admin.dto;

import org.springframework.web.multipart.MultipartFile;

import com.rs.Learnin_Management_System.admin.serviceimpl.CategoryServiceImpl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {
	private String name;
    private MultipartFile  image;


}
