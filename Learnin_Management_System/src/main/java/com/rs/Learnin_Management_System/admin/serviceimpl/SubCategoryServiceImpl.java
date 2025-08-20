package com.rs.Learnin_Management_System.admin.serviceimpl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rs.Learnin_Management_System.admin.dto.SubcategoryDTO;
import com.rs.Learnin_Management_System.admin.entity.SubCategory;
import com.rs.Learnin_Management_System.admin.repository.SubCategoryRepository;
import com.rs.Learnin_Management_System.admin.service.SubcategoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


@Service
public class SubCategoryServiceImpl implements SubcategoryService {

    @Autowired
    private SubCategoryRepository subCategoryRepo;

    private static final String IMAGE_UPLOAD_DIR = "uploads/images/";

    private SubCategory mapToEntity(SubcategoryDTO dto) {
        SubCategory subCategory = new SubCategory();
        subCategory.setName(dto.getName());
        subCategory.setCategory(dto.getCategoryId()); // Assuming this is set as Category entit
        MultipartFile imageFile = dto.getImage();
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                File dir = new File(IMAGE_UPLOAD_DIR);
                if (!dir.exists()) dir.mkdirs();

                String originalFilename = imageFile.getOriginalFilename();
                Path filePath = Paths.get(IMAGE_UPLOAD_DIR, originalFilename);
                Files.write(filePath, imageFile.getBytes());

                subCategory.setImage(originalFilename);
            } catch (IOException e) {
                throw new RuntimeException("Image upload failed: " + e.getMessage());
            }
        }

        return subCategory;
    }

    @Override
    public SubCategory createSubCategory(SubcategoryDTO dto) {
        if (subCategoryRepo.existsByName(dto.getName())) {
            throw new RuntimeException("SubCategory already exists");
        }
        return subCategoryRepo.save(mapToEntity(dto));
    }

    @Override
    public List<SubCategory> getAllSubCategories() {
        return subCategoryRepo.findAll();
    }

    @Override
    public SubCategory updateSubCategory(Long id, SubcategoryDTO dto) {
        SubCategory subCategory = subCategoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        subCategory.setName(dto.getName());
        subCategory.setCategory(dto.getCategoryId());

        MultipartFile imageFile = dto.getImage();
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                File dir = new File(IMAGE_UPLOAD_DIR);
                if (!dir.exists()) dir.mkdirs();

                String originalFilename = imageFile.getOriginalFilename();
                Path filePath = Paths.get(IMAGE_UPLOAD_DIR, originalFilename);
                Files.write(filePath, imageFile.getBytes());

                subCategory.setImage(originalFilename);
            } catch (IOException e) {
                throw new RuntimeException("Image update failed: " + e.getMessage());
            }
        }

        return subCategoryRepo.save(subCategory);
    }

    @Override
    public void deleteSubCategory(Long id) {
        SubCategory subCategory = subCategoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));
        subCategory.setDeletedDate(LocalDateTime.now());
        subCategoryRepo.save(subCategory);
    }

    @Override
    public SubCategory restoreSubCategory(Long id) {
        SubCategory subCategory = subCategoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        if (subCategory.getDeletedDate() == null) {
            throw new RuntimeException("SubCategory is already active");
        }

        subCategory.setDeletedDate(null);
        return subCategoryRepo.save(subCategory);
    }

    @Override
    public SubCategory activateSubCategory(Long id) {
        SubCategory subCategory = subCategoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        subCategory.setActive(true);
        return subCategoryRepo.save(subCategory);
    }

    @Override
    public SubCategory deactivateSubCategory(Long id) {
        SubCategory subCategory = subCategoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        subCategory.setActive(false);
        return subCategoryRepo.save(subCategory);
    }

    @Override
    public Page<SubCategory> getPagedSubCategories(int page, int size, String filter) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        switch (filter.toLowerCase()) {
            case "active":
                return subCategoryRepo.findByDeletedDateIsNull(pageable);
            case "deleted":
                return subCategoryRepo.findByDeletedDateIsNotNull(pageable);
            default:
                return subCategoryRepo.findAll(pageable);
        }
    }

    @Override
    public Page<SubCategory> searchSubCategories(String name, Long categoryId, String filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        if (categoryId != null) {
            switch (filter.toLowerCase()) {
                case "active":
                    return subCategoryRepo.findByNameContainingIgnoreCaseAndCategoryIdAndDeletedDateIsNull(name, categoryId, pageable);
                case "deleted":
                    return subCategoryRepo.findByNameContainingIgnoreCaseAndCategoryIdAndDeletedDateIsNotNull(name, categoryId, pageable);
                default:
                    return subCategoryRepo.findByNameContainingIgnoreCaseAndCategoryId(name, categoryId, pageable);
            }
        } else {
            switch (filter.toLowerCase()) {
                case "active":
                    return subCategoryRepo.findByNameContainingIgnoreCaseAndDeletedDateIsNull(name, pageable);
                case "deleted":
                    return subCategoryRepo.findByNameContainingIgnoreCaseAndDeletedDateIsNotNull(name, pageable);
                default:
                    return subCategoryRepo.findByNameContainingIgnoreCase(name, pageable);
            }
        }
    }

    @Override
    public List<SubCategory> findByDeletedFalse() {
        return subCategoryRepo.findByDeletedDateIsNull();
    }
}
