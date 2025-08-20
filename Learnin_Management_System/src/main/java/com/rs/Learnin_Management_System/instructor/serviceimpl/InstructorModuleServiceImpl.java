package com.rs.Learnin_Management_System.instructor.serviceimpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.instructor.service.InstructorModuleService;

@Service
public class InstructorModuleServiceImpl implements InstructorModuleService {

    @Autowired
    private CourseModuleRepository moduleRepo;

    @Override
    public List<CourseModule> getModulesByCourseId(Long courseId) {
        return moduleRepo.findByCourseIdAndDeletedDateIsNull(courseId);
    }

    @Override
    public CourseModule updateModule(Long moduleId, CourseModuleDTO dto) {
        CourseModule module = moduleRepo.findById(moduleId)
            .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setTitle(dto.getTitle());
        

        return moduleRepo.save(module);
    }
}
