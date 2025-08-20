package com.rs.Learnin_Management_System.admin.serviceimpl;

import com.rs.Learnin_Management_System.admin.dto.CourseChapterContentDto;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.admin.service.CourseChapterContentService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CourseChapterContentServiceImpl implements CourseChapterContentService {

    @Autowired
    private CourseChapterContentRepository contentRepo;

    @Autowired
    private CourseModuleRepository moduleRepo;

    private static final String FILE_UPLOAD_DIR = "uploads/modules/";

    @Override
    public CourseChapterContent createContent(CourseChapterContentDto dto) throws IOException {
        CourseModule module = moduleRepo.findById(dto.getModuleId())
            .orElseThrow(() -> new RuntimeException("Module not found"));

        CourseChapterContent content = new CourseChapterContent();
        content.setTitle(dto.getTitle());
        content.setSequence(dto.getSequence());
        content.setFileType(dto.getFileType());
   
        content.setDurationMinutes(dto.getDurationMinutes());
        content.setModule(module);

        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            String filename = UUID.randomUUID() + "_" + dto.getFile().getOriginalFilename();
            Path path = Paths.get(FILE_UPLOAD_DIR + filename);
            Files.createDirectories(path.getParent());
            Files.copy(dto.getFile().getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            content.setFilePath(filename);
        }

        CourseChapterContent saved = contentRepo.save(content);
        updateModuleStats(module.getId()); // Auto update count & duration
        return saved;
    }

    @Override
    public List<CourseChapterContent> getByModuleId(Long moduleId) {
        return contentRepo.findByModuleIdAndDeletedDateIsNull(moduleId);
    }

    @Override
    public CourseChapterContent updateContent(Long id, CourseChapterContentDto dto) throws IOException {
        CourseChapterContent content = contentRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Content not found"));

        content.setTitle(dto.getTitle());
        content.setSequence(dto.getSequence());
        content.setFileType(dto.getFileType());
       
        content.setDurationMinutes(dto.getDurationMinutes());

        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            String filename = UUID.randomUUID() + "_" + dto.getFile().getOriginalFilename();
            Path path = Paths.get(FILE_UPLOAD_DIR + filename);
            Files.createDirectories(path.getParent());
            Files.copy(dto.getFile().getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            content.setFilePath(filename);
        }

        CourseChapterContent updated = contentRepo.save(content);
        updateModuleStats(updated.getModule().getId());
        return updated;
    }

    @Override
    public void Delete(Long id) {
        CourseChapterContent content = contentRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Content not found"));
   
        contentRepo.delete(content);
  
    }

  

    // 🔄 Auto-update module stats
    private void updateModuleStats(Long moduleId) {
        CourseModule module = moduleRepo.findById(moduleId)
            .orElseThrow(() -> new RuntimeException("Module not found"));

        List<CourseChapterContent> contents = contentRepo.findByModuleIdAndDeletedDateIsNull(moduleId);

        int contentCount = contents.size();

        int totalMinutes = contents.stream()
            .mapToInt(c -> c.getDurationMinutes() != null ? c.getDurationMinutes() : 0)
            .sum();

        module.setContentCount(contentCount);
        module.setTotalLength(String.valueOf(totalMinutes)); // If you want HH:mm:ss, convert here
        moduleRepo.save(module);
    }
    
    @Override
    @Transactional
    public void updateSequence(List<SequenceUpdateRequest> list) {
        for (SequenceUpdateRequest req : list) {
            CourseChapterContent content = contentRepo.findById(req.getId())
                .orElseThrow(() -> new RuntimeException("Content not found with ID: " + req.getId()));

            content.setSequence(req.getSequence());
            contentRepo.save(content);
        }
    }

	@Override
	public void softDelete(Long id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public CourseChapterContent restore(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void updateSequence(Long id, Integer sequence) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public CourseChapterContent getById(Long id) {
	    return contentRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("Content not found with ID: " + id));
	}
}
