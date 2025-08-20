//package com.rs.Learnin_Management_System.seeder;
//
//
//import com.rs.Learnin_Management_System.admin.entity.Course;
//import com.rs.Learnin_Management_System.admin.entity.CourseModule;
//import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
//import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Random;
//
//@Component
//@RequiredArgsConstructor
//public class CourseModuleSeeder implements CommandLineRunner {
//
//    private final CourseModuleRepository moduleRepository;
//    private final CourseRepository courseRepository;
//
//    @Override
//    public void run(String... args) {
//        if (moduleRepository.count() > 0) {
//            System.out.println("CourseModule table already has data. Seeder skipped.");
//            return;
//        }
//
//        List<Course> courses = courseRepository.findAll();
//        if (courses.isEmpty()) {
//            System.out.println("No courses found. Please seed courses first.");
//            return;
//        }
//
//        List<String> moduleNames = Arrays.asList(
//                "Introduction", "Basics of Java", "Advanced Java Concepts", "Spring Boot Fundamentals",
//                "Database Integration", "REST API Development", "Frontend Integration", "React Basics",
//                "React Advanced Patterns", "Project Setup", "Version Control with Git", "Debugging Techniques",
//                "Security Best Practices", "Testing & QA", "Deployment on AWS", "Microservices Architecture",
//                "Docker & Containers", "Kubernetes Basics", "CI/CD Pipelines", "Agile Methodologies",
//                "OOP Principles", "Data Structures", "Algorithms", "File Handling", "Networking in Java",
//                "Multithreading", "Java Streams API", "Lambda Expressions", "Exception Handling",
//                "Design Patterns", "Clean Code Practices", "Refactoring", "Performance Optimization",
//                "Memory Management", "JavaFX Basics", "Swing GUI Development", "Android Development Intro",
//                "Full Stack Integration", "API Security with JWT", "Database Optimization", "NoSQL Databases",
//                "MongoDB Integration", "PostgreSQL Advanced Queries", "MySQL Optimization", "Data Analytics Basics",
//                "Machine Learning Intro", "AI for Developers", "Big Data Concepts", "Hadoop Basics",
//                "Cloud Fundamentals", "Azure Introduction", "GCP Overview", "Serverless Functions",
//                "Event-Driven Architecture", "Message Queues", "Kafka Basics", "RabbitMQ Integration",
//                "Unit Testing with JUnit", "Mockito Basics", "Integration Testing", "TDD Approach",
//                "Behavior-Driven Development", "API Documentation", "Swagger Setup", "Postman Testing",
//                "Mobile App APIs", "WebSockets", "Real-time Chat Implementation", "Push Notifications",
//                "Email Integration", "SMS Gateways", "Payment Gateway Integration", "Stripe API", "PayPal API",
//                "E-commerce Module", "User Authentication", "Authorization & Roles", "Admin Panel",
//                "Dashboard Development", "Charts & Graphs", "PDF Export", "Excel Export", "Logging & Monitoring",
//                "Prometheus & Grafana", "Sentry Integration", "Error Tracking", "Incident Management",
//                "Code Reviews", "Team Collaboration Tools", "GitHub Actions", "Bitbucket Pipelines",
//                "Jenkins Setup", "Ansible Basics", "Terraform Infrastructure", "Cloud Cost Optimization",
//                "Ethical Hacking Basics", "Cybersecurity Fundamentals", "Penetration Testing",
//                "Vulnerability Scanning", "Security Audits", "GDPR Compliance", "Data Privacy Laws"
//                // You can continue extending this list to make 300+ unique names
//        );
//
//        Random random = new Random();
//        int totalModules = 300;
//
//        for (int i = 1; i <= totalModules; i++) {
//            CourseModule module = new CourseModule();
//            module.setTitle(moduleNames.get(random.nextInt(moduleNames.size())) + " - Part " + i);
//            module.setDetails("Detailed explanation for module " + i);
//            module.setIsFree(random.nextBoolean());
//            module.setContentCount(random.nextInt(15) + 1);
//            module.setSequence(i);
//            module.setSerialNumber(i);
//            module.setTotalLength((random.nextInt(4) + 1) + "h " + (random.nextInt(59) + 1) + "m");
//            module.setCreatedDate(LocalDateTime.now());
//           
//
//            Course randomCourse = courses.get(random.nextInt(courses.size()));
//            module.setCourse(randomCourse);
//
//            moduleRepository.save(module);
//        }
//
//        System.out.println(totalModules + " Course Modules seeded successfully!");
//    }
//}
