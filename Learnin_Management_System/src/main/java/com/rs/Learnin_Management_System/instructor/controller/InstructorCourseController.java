package com.rs.Learnin_Management_System.instructor.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.instructor.service.InstructorCourseService;

@RestController
@RequestMapping("/api/instructor/courses")
public class InstructorCourseController {

    @Autowired
    private InstructorCourseService courseService;

    // ✅ Get all courses by authenticated instructor

    // ✅ Create a course  // ✅ Get instructor-specific courses
    @GetMapping("/{instructorId}")
    public ResponseEntity<List<Course>> getMyCourses(@PathVariable Long instructorId) {
        return ResponseEntity.ok(courseService.getMyCourses(instructorId));
    }

    @PostMapping
    public ResponseEntity<Course> create(@RequestBody CourseDTO dto, Principal principal) {
        Long instructorId = getUserIdFromPrincipal(principal);
        return ResponseEntity.ok(courseService.createCourse( dto));
    }

    // ✅ Update course
    @PutMapping("/{id}")
    public ResponseEntity<Course> update(@PathVariable Long id, @RequestBody CourseDTO dto) {
        return ResponseEntity.ok(courseService.updateCourse(id, dto));
    }

    // ✅ Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Course soft-deleted");
    }

    // ✅ Restore
    @PutMapping("/restore/{id}")
    public ResponseEntity<Course> restore(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.restoreCourse(id));
    }

    // Mock method — replace with real JWT principal to instructor ID logic
    private Long getUserIdFromPrincipal(Principal principal) {
        // Assume principal.getName() returns instructor email
        // You can fetch from DB using email → ID
        return 2L; // hardcoded for demo/testing
    }
}
