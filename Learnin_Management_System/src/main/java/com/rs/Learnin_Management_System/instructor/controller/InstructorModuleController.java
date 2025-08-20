package com.rs.Learnin_Management_System.instructor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.instructor.service.InstructorModuleService;

@RestController
@RequestMapping("/api/instructor")
public class InstructorModuleController {

    @Autowired
    private InstructorModuleService moduleService;

    // ✅ GET all modules for a specific course
    @GetMapping("/courses/{courseId}/modules")
    public ResponseEntity<List<CourseModule>> getModules(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleService.getModulesByCourseId(courseId));
    }

    // ✅ UPDATE a specific module
    @PutMapping("/modules/{id}")
    public ResponseEntity<CourseModule> updateModule(
            @PathVariable Long id,
            @RequestBody CourseModuleDTO dto) {
        return ResponseEntity.ok(moduleService.updateModule(id, dto));
    }
}
