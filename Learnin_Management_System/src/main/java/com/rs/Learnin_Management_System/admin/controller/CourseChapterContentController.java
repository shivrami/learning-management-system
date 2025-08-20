package com.rs.Learnin_Management_System.admin.controller;

import com.rs.Learnin_Management_System.admin.dto.CourseChapterContentDto;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.service.CourseChapterContentService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/course-chapter-content")
public class CourseChapterContentController {

    @Autowired
    private CourseChapterContentService contentService;

    @PostMapping("/create")
    public ResponseEntity<?> create(@ModelAttribute CourseChapterContentDto dto) throws IOException{
        return ResponseEntity.ok(contentService.createContent(dto));
    }

    @GetMapping("/by-module/{moduleId}")
    public ResponseEntity<?> getByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(contentService.getByModuleId(moduleId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @ModelAttribute CourseChapterContentDto dto) throws IOException {
        return ResponseEntity.ok(contentService.updateContent(id, dto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> Delete(@PathVariable Long id) {
        contentService.Delete(id);
        return ResponseEntity.ok("Content soft deleted");
    }
    @PutMapping("/update-sequence")
    public ResponseEntity<?> updateSequence(@RequestBody List<SequenceUpdateRequest> requestList) {
        contentService.updateSequence(requestList);
        return ResponseEntity.ok("Sequence updated successfully");
    }


    

}
