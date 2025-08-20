package com.rs.Learnin_Management_System.admin.repository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rs.Learnin_Management_System.admin.entity.SubCategory;



public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    boolean existsByName(String name);

    List<SubCategory> findByDeletedDateIsNull();

    Page<SubCategory> findByDeletedDateIsNull(Pageable pageable);

    Page<SubCategory> findByDeletedDateIsNotNull(Pageable pageable);

    Page<SubCategory> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<SubCategory> findByDeletedDateIsNullAndNameContainingIgnoreCase(String name, Pageable pageable);

    Page<SubCategory> findByDeletedDateIsNotNullAndNameContainingIgnoreCase(String name, Pageable pageable);
    
 // Without category filter
  
    Page<SubCategory> findByNameContainingIgnoreCaseAndDeletedDateIsNull(String name, Pageable pageable);
    Page<SubCategory> findByNameContainingIgnoreCaseAndDeletedDateIsNotNull(String name, Pageable pageable);

    // With categoryId filter
    Page<SubCategory> findByNameContainingIgnoreCaseAndCategoryId(String name, Long categoryId, Pageable pageable);
    Page<SubCategory> findByNameContainingIgnoreCaseAndCategoryIdAndDeletedDateIsNull(String name, Long categoryId, Pageable pageable);
    Page<SubCategory> findByNameContainingIgnoreCaseAndCategoryIdAndDeletedDateIsNotNull(String name, Long categoryId, Pageable pageable);

}