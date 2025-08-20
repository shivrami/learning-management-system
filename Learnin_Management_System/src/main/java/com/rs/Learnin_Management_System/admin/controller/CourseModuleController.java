package com.rs.Learnin_Management_System.admin.controller;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.service.CourseModuleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/course-module")
public class CourseModuleController {

    @Autowired
    private CourseModuleService moduleService;

    // ✅ Create module (courseId in URL for validation, logic uses DTO)
    @PostMapping("/create/{courseId}")
    public ResponseEntity<CourseModule> create(@PathVariable Long courseId,
                                               @RequestBody CourseModuleDTO dto) {
        return ResponseEntity.ok(moduleService.createModule(courseId, dto));
    }

    // ✅ Update module
    @PutMapping("/update/{id}")
    public ResponseEntity<CourseModule> update(@PathVariable Long id,
                                               @RequestBody CourseModuleDTO dto) {
        return ResponseEntity.ok(moduleService.updateModule(id, dto));
    }

    // ✅ Soft-delete module
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        moduleService.deleteModule(id);
        return ResponseEntity.ok().build();
    }

    // ✅ Restore deleted module
    @PutMapping("/restore/{id}")
    public ResponseEntity<CourseModule> restore(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.restoreModule(id));
    }

    // ✅ Get modules by course ID (only active ones)
    @GetMapping("/list/{courseId}")
    public ResponseEntity<List<CourseModule>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleService.getModulesByCourseId(courseId));
    }

    // ✅ Make module free
    @PutMapping("/make-free/{id}")
    public ResponseEntity<CourseModule> makeFree(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.makeModuleFree(id));
    }
 // ✅ Get a module by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseModule> getById(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.getModuleById(id));
    }
    
    @PutMapping("/fix-total-length")
    public ResponseEntity<String> fixOldTotalLengthFormats() {
    	moduleService.fixOldTotalLengthFormats();
        return ResponseEntity.ok("Old totalLength values updated to formatted style");
    }


    // ✅ Make module paid
    @PutMapping("/make-paid/{id}")
    public ResponseEntity<CourseModule> makePaid(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.makeModulePaid(id));
    }
    
    @PutMapping("/update-sequence")
    public ResponseEntity<String> updateModuleSequences(@RequestBody List<SequenceUpdateRequest> modules) {
        moduleService.updateSequences(modules);
        return ResponseEntity.ok("Sequences updated successfully");
    }

    
}
