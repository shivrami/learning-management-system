//package com.rs.Learnin_Management_System.seeder;
//
//import com.rs.Learnin_Management_System.entity.Role;
//import com.rs.Learnin_Management_System.entity.Status;
//import com.rs.Learnin_Management_System.entity.User;
//import com.rs.Learnin_Management_System.repository.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//@Component
//public class UserSeeder implements CommandLineRunner {
//
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    public UserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Override
//    public void run(String... args) {
//        System.out.println("===== Running UserSeeder =====");
//     // 1 Admin
//        seedUser("admin@example.com", "Admin User", Role.ADMIN, Status.Active);
//
//        // 2 Instructors
//        seedUser("instructor1@example.com", "Instructor One", Role.INSTRUCTOR, Status.Active);
//        seedUser("instructor2@example.com", "Instructor Two", Role.INSTRUCTOR, Status.Active);
//
//        // 7 Students
//        seedUser("student1@example.com", "Student One", Role.STUDENT, Status.Active);
//        seedUser("student2@example.com", "Student Two", Role.STUDENT, Status.Active);
//        seedUser("student3@example.com", "Student Three", Role.STUDENT, Status.Active);
//        seedUser("student4@example.com", "Student Four", Role.STUDENT, Status.Active);
//        seedUser("student5@example.com", "Student Five", Role.STUDENT, Status.Active);
//        seedUser("student6@example.com", "Student Six", Role.STUDENT, Status.Active);
//        seedUser("student7@example.com", "Student Seven", Role.STUDENT, Status.Active);
//
//        System.out.println("===== UserSeeder Finished =====");
//        System.out.println("===== UserSeeder Finished =====");
//    }
//
//    private void seedUser(String email, String fullname, Role role, Status status) {
//        if (userRepository.findByEmail(email).isEmpty()) {
//            User user = new User();
//            user.setEmail(email);
//            user.setFullname(fullname);
//            user.setPhone("9999999999");
//            user.setPassword(passwordEncoder.encode("123456")); // default password
//            user.setImage(null);
//            user.setRole(role);
//            user.setStatus(status);
//            userRepository.save(user);
//            System.out.println("✅ Seeded user: " + email);
//        } else {
//            System.out.println("⚠️ User already exists: " + email);
//        }
//    }
//}
