//package com.rs.Learnin_Management_System.seeder;
//
//import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
//import com.rs.Learnin_Management_System.admin.entity.CourseModule;
//import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
//import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.Random;
//
//@Component
//@RequiredArgsConstructor
//public class CourseChapterContentSeeder {
//
//    private final CourseChapterContentRepository contentRepo;
//    private final CourseModuleRepository moduleRepo;
//    private final Random random = new Random();
//
//    private static final List<String> SAMPLE_TITLES = Arrays.asList(
//        "Introduction to Java", "Spring Boot Basics", "React Fundamentals", "REST API with Spring",
//        "Advanced Java Streams", "Database Relationships in JPA", "Microservices Architecture",
//        "Frontend State Management", "Data Structures: Arrays", "Data Structures: Linked Lists",
//        "Algorithms: Sorting", "Algorithms: Searching", "Git & GitHub Basics", "Docker Essentials",
//        "Kubernetes Deployment", "Cloud Computing Basics", "AWS EC2 Setup", "Lambda Functions in AWS",
//        "CI/CD with Jenkins", "Unit Testing with JUnit", "Mockito in Action", "Debugging in IntelliJ",
//        "Error Handling Best Practices", "Authentication & Authorization", "OAuth2 Integration",
//        "File Upload in Spring Boot", "Image Optimization for Web", "Java Multithreading",
//        "Concurrency in Java", "Design Patterns: Singleton", "Design Patterns: Factory",
//        "SOLID Principles in OOP", "Clean Code Practices", "Refactoring Legacy Code",
//        "Introduction to SQL", "Joins in SQL", "Indexes & Query Optimization", "NoSQL Databases",
//        "MongoDB CRUD Operations", "Firebase Integration", "WebSocket in Spring Boot",
//        "Real-Time Chat Application", "Payment Gateway Integration", "Stripe API in Spring",
//        "Razorpay API in Java", "Internationalization (i18n)", "Localization in React",
//        "Responsive UI with Tailwind", "Animations with Framer Motion", "State Management with Redux",
//        "React Hooks Deep Dive", "Lifecycle Methods in React", "Custom Hooks in React",
//        "Next.js Basics", "Server-Side Rendering in Next.js", "Static Site Generation",
//        "SEO for Web Developers", "Google Analytics Integration", "Security Best Practices",
//        "Cross-Site Scripting Prevention", "SQL Injection Prevention", "CSRF Protection",
//        "API Rate Limiting", "Caching with Redis", "Session Management", "JWT Authentication",
//        "Two-Factor Authentication", "Password Hashing with BCrypt", "Performance Optimization",
//        "Lazy Loading in React", "Code Splitting in Web Apps", "Tree Shaking in Webpack",
//        "Web Vitals Monitoring", "Progressive Web Apps (PWA)", "Offline Support in Web Apps",
//        "Accessibility in Web Development", "ARIA Roles in HTML", "Screen Reader Testing",
//        "DevOps Introduction", "Monitoring with Prometheus", "Logging with ELK Stack",
//        "Serverless Computing", "Event-Driven Architecture", "Message Queues with RabbitMQ",
//        "Kafka Streams Basics", "GraphQL API Basics", "Apollo Client in React",
//        "Error Boundaries in React", "Suspense in React", "React Concurrent Mode",
//        "Testing with Cypress", "Integration Testing", "End-to-End Testing",
//        "Test-Driven Development (TDD)", "Behavior-Driven Development (BDD)",
//        "AI & Machine Learning Basics", "Python for Data Science", "Pandas Library in Python",
//        "NumPy Fundamentals", "Matplotlib & Data Visualization", "Scikit-Learn Basics",
//        "Deep Learning with TensorFlow", "PyTorch for Beginners", "Natural Language Processing",
//        "Chatbot Development", "Computer Vision Basics", "OpenCV Image Processing",
//        "Speech Recognition", "Recommendation Systems", "Time Series Analysis",
//        "Big Data Processing with Hadoop", "Spark DataFrames", "ETL Pipelines with Airflow",
//        "Data Warehousing", "Business Intelligence Dashboards", "Power BI Basics"
//        // Add more until ~200 and loop them to get 700 entries
//    );
//
//    @PostConstruct
//    public void seed() {
//        if (contentRepo.count() > 0) return; // Avoid duplicate seeding
//
//        List<CourseModule> modules = moduleRepo.findAll();
//        if (modules.isEmpty()) {
//            System.out.println("⚠ No modules found. Please seed CourseModule first.");
//            return;
//        }
//
//        int targetCount = 700;
//        int sequence = 1;
//
//        for (int i = 0; i < targetCount; i++) {
//            CourseChapterContent content = new CourseChapterContent();
//            content.setTitle(SAMPLE_TITLES.get(i % SAMPLE_TITLES.size()));
//            content.setSequence(sequence++);
//            content.setFileType(randomFileType());
//            content.setFree(random.nextBoolean());
//            content.setDurationMinutes(random.nextInt(58) + 3); // 3–60 minutes
//            content.setFilePath("/uploads/files/sample" + (i+1) + ".mp4");
//            content.setModule(modules.get(random.nextInt(modules.size())));
//            contentRepo.save(content);
//        }
//
//        System.out.println("✅ Seeded " + targetCount + " CourseChapterContent records.");
//    }
//
//    private String randomFileType() {
//        String[] types = {"VIDEO", "PDF", "QUIZ", "ASSIGNMENT", "TEXT"};
//        return types[random.nextInt(types.length)];
//    }
//}
