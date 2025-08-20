package com.rs.Learnin_Management_System.admin.service;

import java.util.List;


import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;

public interface CourseModuleService {
    CourseModule createModule(Long courseId, CourseModuleDTO dto);
    List<CourseModule> getModulesByCourseId(Long courseId);
    CourseModule updateModule(Long id, CourseModuleDTO dto);
    void deleteModule(Long id);
    CourseModule restoreModule(Long id);
	CourseModule makeModulePaid(Long moduleId);
	CourseModule makeModuleFree(Long moduleId);
	CourseModule getModuleById(Long id);
	void fixOldTotalLengthFormats();
	void updateSequences(List<SequenceUpdateRequest> modules);
	
	
	
}
