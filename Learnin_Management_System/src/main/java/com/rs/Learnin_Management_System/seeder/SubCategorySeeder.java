//package com.rs.Learnin_Management_System.seeder;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import com.rs.Learnin_Management_System.admin.entity.Category;
//import com.rs.Learnin_Management_System.admin.entity.SubCategory;
//import com.rs.Learnin_Management_System.admin.repository.CategoryRepository;
//import com.rs.Learnin_Management_System.admin.repository.SubCategoryRepository;
//
//import java.util.Optional;
//
//@Component
//public class SubCategorySeeder implements CommandLineRunner {
//
//    private final SubCategoryRepository subCategoryRepository;
//    private final CategoryRepository categoryRepository;
//
//    public SubCategorySeeder(SubCategoryRepository subCategoryRepository,
//                              CategoryRepository categoryRepository) {
//        this.subCategoryRepository = subCategoryRepository;
//        this.categoryRepository = categoryRepository;
//    }
//
//    @Override
//    public void run(String... args) {
//        System.out.println("===== Running SubCategorySeeder =====");
//
//        // Example: link to existing categories (make sure these categories are already seeded)
//        Optional<Category> programming = categoryRepository.findById(1L);
//        Optional<Category> design = categoryRepository.findById(2L);
//
//        programming.ifPresent(cat -> {
//            seedSubCategory("Java Basics", true, "java.jpg", cat);
//            seedSubCategory("Python for Beginners", true, "python.jpg", cat);
//            seedSubCategory("Spring Boot Advanced", false, "spring.jpg", cat);
//        });
//
//        design.ifPresent(cat -> {
//            seedSubCategory("UI/UX Fundamentals", true, "uiux.jpg", cat);
//            seedSubCategory("Graphic Design", true, "graphic.jpg", cat);
//        });
//
//        System.out.println("===== SubCategorySeeder Finished =====");
//    }
//
//    private void seedSubCategory(String name, boolean active, String image, Category category) {
//        boolean exists = subCategoryRepository.findAll()
//                .stream()
//                .anyMatch(s -> s.getName().equalsIgnoreCase(name) && s.getCategory().equals(category));
//
//        if (!exists) {
//            SubCategory subCategory = new SubCategory();
//            subCategory.setName(name);
//            subCategory.setActive(active);
//            subCategory.setImage(image);
//            subCategory.setCategory(category);
//            subCategoryRepository.save(subCategory);
//            System.out.println("✅ Seeded subcategory: " + name + " (Category: " + category.getName() + ")");
//        } else {
//            System.out.println("⚠️ Subcategory already exists: " + name);
//        }
//    }
//}
