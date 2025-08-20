package com.rs.Learnin_Management_System.admin.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.dto.SequenceUpdateRequest;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.repository.CourseChapterContentRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.admin.service.CourseModuleService;

@Service
public class CourseModuleServiceImpl implements CourseModuleService {

    @Autowired
    private CourseModuleRepository moduleRepo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private CourseChapterContentRepository chapterContentRepo;

    @Override
    public CourseModule createModule(Long courseId, CourseModuleDTO dto) {
        if (!courseId.equals(dto.getCourseId())) {
            throw new RuntimeException("Course ID in URL and DTO do not match.");
        }

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Integer maxSerial = moduleRepo.findMaxSerialNumberByCourseId(courseId).orElse(0);
        int nextSerial = maxSerial + 1;

        CourseModule module = new CourseModule();
        module.setTitle(dto.getTitle());
        module.setDetails(dto.getDetails());
        module.setSerialNumber(nextSerial);
        module.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : true);
        module.setCourse(course);

        // Initially save to generate module ID
        CourseModule savedModule = moduleRepo.save(module);

        // Fetch content stats (auto calculation)
        updateContentStats(savedModule);

        return moduleRepo.save(savedModule);
    }

    @Override
    public CourseModule updateModule(Long id, CourseModuleDTO dto) {
        CourseModule module = moduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setTitle(dto.getTitle());
        module.setDetails(dto.getDetails());
        module.setSerialNumber(dto.getSerialnumber());
        module.setIsFree(dto.getIsFree());

        // Automatically update stats
        updateContentStats(module);

        return moduleRepo.save(module);
    }

    private void updateContentStats(CourseModule module) {
        List<CourseChapterContent> contents = chapterContentRepo.findByModuleIdAndDeletedDateIsNull(module.getId());

        int count = contents.size();
        module.setContentCount(count);

        int totalMinutes = contents.stream()
            .mapToInt(c -> c.getDurationMinutes() != null ? c.getDurationMinutes() : 0)
            .sum();

        // ✅ This is the correct line
        module.setTotalLength(formatDuration(totalMinutes)); // sets like "1h 54m"

    }
    
    @Override
    public void fixOldTotalLengthFormats() {
        List<CourseModule> allModules = moduleRepo.findAll(); // or a custom query for only affected ones

        for (CourseModule module : allModules) {
            try {
                // Try parsing old numeric value
                int minutes = Integer.parseInt(module.getTotalLength());
                module.setTotalLength(formatDuration(minutes));
                moduleRepo.save(module);
            } catch (NumberFormatException e) {
                // Already formatted (e.g., "1h 45m"), skip
            }
        }
    }


    private String formatDuration(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours).append("h");
        }
        if (minutes > 0 || hours == 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(minutes).append("m");
        }

        return sb.toString();
    }

    @Override
    public List<CourseModule> getModulesByCourseId(Long courseId) {
    	fixOldTotalLengthFormats();
        return moduleRepo.findByCourseIdAndDeletedDateIsNull(courseId);
    }

    @Override
    public void deleteModule(Long id) {
        CourseModule module = moduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setDeletedDate(LocalDateTime.now());
        moduleRepo.save(module);
    }

    @Override
    public CourseModule restoreModule(Long id) {
        CourseModule module = moduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (module.getDeletedDate() == null) {
            throw new RuntimeException("Module is already active");
        }

        module.setDeletedDate(null);
        return moduleRepo.save(module);
    }

    @Override
    public CourseModule makeModulePaid(Long moduleId) {
        CourseModule module = moduleRepo.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setIsFree(false);
        return moduleRepo.save(module);
    }

    @Override
    public CourseModule makeModuleFree(Long moduleId) {
        CourseModule module = moduleRepo.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setIsFree(true);
        return moduleRepo.save(module);
    }

    @Override
    public CourseModule getModuleById(Long id) {
        return moduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found with ID: " + id));
    }

    @Override
    public void updateSequences(List<SequenceUpdateRequest> modules) {
        for (SequenceUpdateRequest req : modules) {
            CourseModule module = moduleRepo.findById(req.getId())
                .orElseThrow(() -> new RuntimeException("Module not found with ID: " + req.getId()));
            module.setSequence(req.getSequence());
            moduleRepo.save(module);
        }
    }


    
    
   


}
