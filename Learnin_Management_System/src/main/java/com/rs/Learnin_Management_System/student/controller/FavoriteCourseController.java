package com.rs.Learnin_Management_System.student.controller;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.student.service.StudentCourseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/favorites")
public class FavoriteCourseController {

    @Autowired
    private StudentCourseService favoriteService;

    @PostMapping("/add")
    public ResponseEntity<String> addFavorite(@RequestParam Long studentId, @RequestParam Long courseId) {
        favoriteService.addToFavorites(studentId, courseId);
        return ResponseEntity.ok("Added to favorites");
    }
    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFavorite(@RequestParam Long studentId, @RequestParam Long courseId) {
        favoriteService.removeFromFavorites(studentId, courseId);
        return ResponseEntity.ok("Removed from favorites");
    }

   
}
