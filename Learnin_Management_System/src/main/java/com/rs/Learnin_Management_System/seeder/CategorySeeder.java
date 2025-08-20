//package com.rs.Learnin_Management_System.seeder;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import com.rs.Learnin_Management_System.admin.entity.Category;
//import com.rs.Learnin_Management_System.admin.repository.CategoryRepository;
//
//@Component
//public class CategorySeeder implements CommandLineRunner {
//
//    private final CategoryRepository categoryRepository;
//
//    public CategorySeeder(CategoryRepository categoryRepository) {
//        this.categoryRepository = categoryRepository;
//    }
//
//    @Override
//    public void run(String... args) {
//        System.out.println("===== Running CategorySeeder =====");
//
//        seedCategory("Programming", true, "programming.jpg");
//        seedCategory("Data Science", true, "data_science.jpg");
//        seedCategory("Design", true, "design.jpg");
//        seedCategory("Business", false, "business.jpg");
//        seedCategory("Marketing", true, "marketing.jpg");
//
//        System.out.println("===== CategorySeeder Finished =====");
//    }
//
//    private void seedCategory(String name, boolean active, String image) {
//        if (categoryRepository.findAll().stream().noneMatch(c -> c.getName().equalsIgnoreCase(name))) {
//            Category category = new Category();
//            category.setName(name);
//            category.setActive(active);
//            category.setImage(image);
//            categoryRepository.save(category);
//            System.out.println("✅ Seeded category: " + name);
//        } else {
//            System.out.println("⚠️ Category already exists: " + name);
//        }
//    }
//}
