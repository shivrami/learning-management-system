//package com.rs.Learnin_Management_System.seeder;
//
//import com.rs.Learnin_Management_System.admin.entity.Course;
//import com.rs.Learnin_Management_System.admin.entity.SubCategory;
//import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
//import com.rs.Learnin_Management_System.admin.repository.SubCategoryRepository;
//import com.rs.Learnin_Management_System.entity.User;
//import com.rs.Learnin_Management_System.enums.CourseStatus;
//import com.rs.Learnin_Management_System.repository.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Optional;
//
//@Component
//public class CourseSeeder implements CommandLineRunner {
//
//    private final CourseRepository courseRepository;
//    private final UserRepository userRepository;
//    private final SubCategoryRepository subCategoryRepository;
//
//    public CourseSeeder(CourseRepository courseRepository,
//                        UserRepository userRepository,
//                        SubCategoryRepository subCategoryRepository) {
//        this.courseRepository = courseRepository;
//        this.userRepository = userRepository;
//        this.subCategoryRepository = subCategoryRepository;
//    }
//
//    @Override
//    public void run(String... args) {
//        System.out.println("===== Running CourseSeeder =====");
//
//        Optional<User> instructor = userRepository.findByEmail("instructor1@example.com");
//
//        if (instructor.isEmpty()) {
//            System.out.println("❌ Instructor not found. Cannot seed courses.");
//            return;
//        }
//
//        // Example subcategory IDs and related courses
//        addCoursesForSubCategory(1L, instructor.get(), List.of(
//                "Java Fundamentals", "Advanced Java", "Spring Boot Masterclass", "Java Design Patterns",
//                "Java Concurrency in Practice", "Java Data Structures", "Java for Web Development",
//                "Java Streams and Lambda", "JavaFX UI Development", "Unit Testing with JUnit"
//        ));
//
//        addCoursesForSubCategory(2L, instructor.get(), List.of(
//                "Python Basics", "Python Advanced", "Django for Beginners", "Flask Web Development",
//                "Data Science with Python", "Machine Learning with Python", "Deep Learning with TensorFlow",
//                "Python for Automation", "Python for Data Analysis", "Web Scraping with Python"
//        ));
//
//        addCoursesForSubCategory(3L, instructor.get(), List.of(
//                "HTML & CSS Fundamentals", "Responsive Web Design", "JavaScript Basics", "Advanced JavaScript",
//                "React JS for Beginners", "React Hooks & Context API", "Node.js Fundamentals",
//                "Express.js Crash Course", "Fullstack Development", "Frontend Performance Optimization"
//        ));
//
//        addCoursesForSubCategory(4L, instructor.get(), List.of(
//                "Photoshop Basics", "Advanced Photoshop", "Illustrator Essentials", "UI/UX Design Principles",
//                "Figma for Beginners", "Prototyping with Figma", "Canva for Creatives",
//                "Digital Illustration", "Logo Design Masterclass", "Design Thinking Process"
//        ));
//
//        addCoursesForSubCategory(5L, instructor.get(), List.of(
//                "Business Management Fundamentals", "Entrepreneurship Essentials", "Project Management Basics",
//                "Agile & Scrum Methodology", "Leadership Skills", "Time Management Mastery",
//                "Effective Communication", "Marketing Strategies", "Startup Fundraising",
//                "Business Analytics for Beginners"
//        ));
//
//        addCoursesForSubCategory(6L, instructor.get(), List.of(
//                "SEO Fundamentals", "Advanced SEO", "Google Ads Mastery", "Facebook Ads Masterclass",
//                "Content Marketing Strategy", "Social Media Marketing", "Affiliate Marketing",
//                "Email Marketing Basics", "Brand Marketing", "Digital Marketing Analytics"
//        ));
//
//        System.out.println("===== CourseSeeder Finished =====");
//    }
//
//    private void addCoursesForSubCategory(Long subCategoryId, User instructor, List<String> courseNames) {
//        Optional<SubCategory> subCategoryOpt = subCategoryRepository.findById(subCategoryId);
//        if (subCategoryOpt.isEmpty()) {
//            System.out.println("⚠️ SubCategory ID " + subCategoryId + " not found. Skipping.");
//            return;
//        }
//
//        SubCategory subCategory = subCategoryOpt.get();
//
//        for (String title : courseNames) {
//            boolean exists = courseRepository.findAll()
//                    .stream()
//                    .anyMatch(c -> c.getTitle().equalsIgnoreCase(title));
//
//            if (!exists) {
//                Course course = new Course();
//                course.setTitle(title);
//                course.setDescription("Comprehensive course on " + title + ".");
//                course.setPrice(new BigDecimal("499.00"));
//                course.setMrp(new BigDecimal("999.00"));
//                course.setDiscount(new BigDecimal("50.00"));
//                course.setIsFree(false);
//                course.setThumbnail(title.replaceAll(" ", "_").toLowerCase() + ".jpg");
//                course.setVideoUrl("https://example.com/" + title.replaceAll(" ", "-").toLowerCase() + ".mp4");
//                course.setStatus(CourseStatus.PUBLISHED);
//                course.setActive(true);
//                course.setInstructor(instructor);
//                course.setSubcategory(subCategory);
//                courseRepository.save(course);
//                System.out.println("✅ Seeded course: " + title + " (SubCategory: " + subCategory.getName() + ")");
//            } else {
//                System.out.println("⚠️ Course already exists: " + title);
//            }
//        }
//    }
//}
