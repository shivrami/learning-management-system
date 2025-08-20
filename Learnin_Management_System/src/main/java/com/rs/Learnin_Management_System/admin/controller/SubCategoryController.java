package com.rs.Learnin_Management_System.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.admin.dto.SubcategoryDTO;
import com.rs.Learnin_Management_System.admin.entity.SubCategory;
import com.rs.Learnin_Management_System.admin.service.SubcategoryService;



@RestController
@RequestMapping("/api/admin/subcategory")
public class SubCategoryController {

    @Autowired
    private SubcategoryService subCategoryService;

    @PostMapping
    public ResponseEntity<SubCategory> create(@ModelAttribute SubcategoryDTO dto) {
        return ResponseEntity.ok(subCategoryService.createSubCategory(dto));
    }

    @GetMapping
    public ResponseEntity<List<SubCategory>> getAll() {
        return ResponseEntity.ok(subCategoryService.getAllSubCategories());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubCategory> update(@PathVariable Long id, @ModelAttribute SubcategoryDTO dto) {
        return ResponseEntity.ok(subCategoryService.updateSubCategory(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        subCategoryService.deleteSubCategory(id);
        return ResponseEntity.ok("Subcategory deleted (soft)");
    }

    @PutMapping("/restore/{id}")
    public ResponseEntity<SubCategory> restore(@PathVariable Long id) {
        return ResponseEntity.ok(subCategoryService.restoreSubCategory(id));
    }

    @PutMapping("/activate/{id}")
    public ResponseEntity<SubCategory> activate(@PathVariable Long id) {
        return ResponseEntity.ok(subCategoryService.activateSubCategory(id));
    }

    @PutMapping("/deactivate/{id}")
    public ResponseEntity<SubCategory> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(subCategoryService.deactivateSubCategory(id));
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<SubCategory>> getPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "all") String filter) {
        return ResponseEntity.ok(subCategoryService.getPagedSubCategories(page, size, filter));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<SubCategory>> search(
            @RequestParam String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "all") String filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
            subCategoryService.searchSubCategories(name, categoryId, filter, page, size)
        );
    }


    
 

}
