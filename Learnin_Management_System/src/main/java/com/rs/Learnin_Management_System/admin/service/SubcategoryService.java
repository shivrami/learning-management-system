package com.rs.Learnin_Management_System.admin.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.rs.Learnin_Management_System.admin.dto.SubcategoryDTO;
import com.rs.Learnin_Management_System.admin.entity.SubCategory;

public interface SubcategoryService {

	SubCategory createSubCategory(SubcategoryDTO dto);

	List<SubCategory> getAllSubCategories();

	SubCategory updateSubCategory(Long id, SubcategoryDTO dto);

	void deleteSubCategory(Long id);

	SubCategory restoreSubCategory(Long id);

	SubCategory activateSubCategory(Long id);

	SubCategory deactivateSubCategory(Long id);

	Page<SubCategory> getPagedSubCategories(int page, int size, String filter);

	Page<SubCategory> searchSubCategories(String name, Long categoryId, String filter, int page, int size);

	List<SubCategory> findByDeletedFalse();
    
}
