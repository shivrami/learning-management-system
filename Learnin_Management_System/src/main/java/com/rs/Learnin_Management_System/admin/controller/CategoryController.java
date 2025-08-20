package com.rs.Learnin_Management_System.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.rs.Learnin_Management_System.admin.dto.CategoryDTO;
import com.rs.Learnin_Management_System.admin.entity.Category;
import com.rs.Learnin_Management_System.admin.service.CategoryService;

@RestController
@RequestMapping("/api/admin/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    
    @PostMapping
    public ResponseEntity<Category> create(
            @RequestParam("name") String name,
            @RequestParam("image") MultipartFile image) {

        CategoryDTO dto = new CategoryDTO();
        dto.setName(name);
        dto.setImage(image);

        return ResponseEntity.ok(categoryService.createCategory(dto));
    }

    
    @GetMapping
    public ResponseEntity<List<Category>> getAll() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    
    @GetMapping("/active")
    public ResponseEntity<List<Category>> getActiveCategories() {
        return ResponseEntity.ok(categoryService.findByDeletedFalse());
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        CategoryDTO dto = new CategoryDTO();
        dto.setName(name);
        dto.setImage(image);

        return ResponseEntity.ok(categoryService.updateCategory(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Category soft-deleted");
    }
    
    
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<Category> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.deactivateCategory(id));
    }

   
    @PutMapping("/activate/{id}")
    public ResponseEntity<Category> activate(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.activateCategory(id));
    }
    @GetMapping("/paged")
    public ResponseEntity<Page<Category>> getPagedCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "all") String filter // "active", "deleted", "all"
    ) {
        return ResponseEntity.ok(categoryService.getPagedCategories(page, size, filter));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Category>> search(
        @RequestParam(defaultValue = "") String name,
        @RequestParam(defaultValue = "all") String filter,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(categoryService.searchCategories(name, filter, page, size));
    }

   


    // ✅ Restore category
    @PutMapping("/restore/{id}")
    public ResponseEntity<Category> restore(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.restoreCategory(id));
    }
}
