package com.rs.Learnin_Management_System.admin.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.rs.Learnin_Management_System.admin.dto.CategoryDTO;
import com.rs.Learnin_Management_System.admin.entity.Category;

public interface CategoryService {
    Category createCategory(CategoryDTO categoryDTO);
    List<Category> getAllCategories();
    Category updateCategory(Long id, CategoryDTO categoryDTO);
    void deleteCategory(Long id);
    Category restoreCategory(Long id);
    List<Category> findByDeletedFalse(); // Return only non-deleted categories
	Category deactivateCategory(Long id);
	Category activateCategory(Long id);
	Page<Category> searchCategories(String name, String filter, int page, int size);
	Page<Category> getPagedCategories(int page, int size, String filter);
	
}
