package com.rs.Learnin_Management_System.instructor.service;
import java.util.List;
import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;

public interface InstructorModuleService {
    List<CourseModule> getModulesByCourseId(Long courseId);
    CourseModule updateModule(Long moduleId, CourseModuleDTO dto);
}