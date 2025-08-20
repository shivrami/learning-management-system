package com.rs.Learnin_Management_System.admin.service;

import com.rs.Learnin_Management_System.admin.dto.CourseChapterContentDto;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;

import io.jsonwebtoken.io.IOException;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface CourseChapterContentService {
    CourseChapterContent createContent(CourseChapterContentDto dto) throws IOException, java.io.IOException;
    List<CourseChapterContent> getByModuleId(Long moduleId);
    CourseChapterContent updateContent(Long id, CourseChapterContentDto dto) throws IOException, java.io.IOException;
    void softDelete(Long id);
    CourseChapterContent restore(Long id);
	void Delete(Long id);
	void updateSequence(Long id, Integer sequence);
	
	void updateSequence(List<SequenceUpdateRequest> requestList);
	CourseChapterContent getById(Long contentId);
	
}
