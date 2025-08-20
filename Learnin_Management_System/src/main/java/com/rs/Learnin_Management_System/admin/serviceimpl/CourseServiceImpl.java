package com.rs.Learnin_Management_System.admin.serviceimpl;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.SubCategory;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.admin.repository.SubCategoryRepository;
import com.rs.Learnin_Management_System.admin.service.CourseService;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.enums.CourseStatus;
import com.rs.Learnin_Management_System.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private SubCategoryRepository subCategoryRepo;

    @Autowired
    private UserRepository userRepo;

    @Value("${app.upload.video-dir:uploads/videos/}")
    private String videoUploadDir;

    @Value("${app.upload.image-dir:uploads/images/}")
    private String imageUploadDir;

    @Value("${app.upload.max-image-size:50MB}")
    private String maxImageSize;
    
    @Value("${app.upload.max-video-size:100MB}")
    private String maxVideoSize;

    private BigDecimal calculatePrice(BigDecimal mrp, BigDecimal discount, Boolean isFree) {
        if (isFree != null && isFree) return BigDecimal.ZERO;
        if (mrp == null) mrp = BigDecimal.ZERO;
        if (discount == null) discount = BigDecimal.ZERO;
        return mrp.subtract(discount).max(BigDecimal.ZERO);
    }

    private String saveFile(MultipartFile file, String uploadDir, boolean isVideo) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Validate file size based on file type
        long maxSizeBytes = isVideo ? 100L * 1024 * 1024 : 50L * 1024 * 1024; // 100MB for videos, 50MB for images
        String maxSizeText = isVideo ? "100MB" : "50MB";
        
        if (file.getSize() > maxSizeBytes) {
            throw new RuntimeException("File size exceeds maximum limit of " + maxSizeText);
        }

        // Ensure the upload directory path ends with separator and create absolute path
        String normalizedUploadDir = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
        File dir = new File(normalizedUploadDir);
        
        // Create directory with parent directories if they don't exist
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new RuntimeException("Failed to create upload directory: " + normalizedUploadDir);
            }
            System.out.println("Created directory: " + dir.getAbsolutePath());
        }

        // Generate unique filename with UUID to avoid conflicts
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String uniqueName = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + fileExtension;
        Path filePath = Paths.get(normalizedUploadDir, uniqueName);
        
        try {
            Files.write(filePath, file.getBytes());
            System.out.println("File saved successfully: " + filePath.toString());
            return uniqueName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage(), e);
        }
    }

    private void deleteFile(String filename, String uploadDir) {
        if (filename != null && !filename.isEmpty()) {
            try {
                // Ensure the upload directory path ends with separator
                String normalizedUploadDir = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
                Path filePath = Paths.get(normalizedUploadDir, filename);
                boolean deleted = Files.deleteIfExists(filePath);
                if (deleted) {
                    System.out.println("Deleted file: " + filePath.toString());
                }
            } catch (IOException e) {
                // Log the error but don't throw exception
                System.err.println("Failed to delete file: " + filename + " - " + e.getMessage());
            }
        }
    }

    private Course mapToEntity(CourseDTO dto) {
        Course course = new Course();
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setMrp(dto.getMrp());
        course.setDiscount(dto.getDiscount() != null ? dto.getDiscount() : BigDecimal.ZERO);
        course.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : false);
        course.setPrice(calculatePrice(dto.getMrp(), dto.getDiscount(), course.getIsFree()));
        course.setStatus(dto.getStatus() != null ? dto.getStatus() : CourseStatus.DRAFT);
        course.setCreatedDate(LocalDateTime.now());
        course.setActive(true);

        SubCategory subCategory = subCategoryRepo.findById(dto.getSubcategoryId())
                .orElseThrow(() -> new RuntimeException("Subcategory not found with ID: " + dto.getSubcategoryId()));
        course.setSubcategory(subCategory);

        User instructor = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + dto.getUserId()));
        course.setInstructor(instructor);

        // Handle file uploads separately to avoid FileCountLimitExceededException
        handleFileUploads(course, dto);

        return course;
    }

    private void handleFileUploads(Course course, CourseDTO dto) {
        try {
            // Handle thumbnail upload
            if (dto.getThumbnail() != null && !dto.getThumbnail().isEmpty()) {
                validateImageFile(dto.getThumbnail());
                System.out.println("Uploading thumbnail to: " + imageUploadDir);
                String thumbnailName = saveFile(dto.getThumbnail(), imageUploadDir, false);
                course.setThumbnail(thumbnailName);
            }

            // Handle video upload - specifically ensure it goes to video directory
            if (dto.getVideo() != null && !dto.getVideo().isEmpty()) {
                validateVideoFile(dto.getVideo());
                System.out.println("Uploading video to: " + videoUploadDir);
                String videoName = saveFile(dto.getVideo(), videoUploadDir, true);
                course.setVideoUrl(videoName);
                System.out.println("Video uploaded successfully with name: " + videoName);
            }
        } catch (IOException e) {
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    private void validateImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Invalid image file type: " + contentType);
        }
        
        String[] allowedTypes = {"image/jpeg", "image/png", "image/gif", "image/webp"};
        boolean isValidType = false;
        for (String type : allowedTypes) {
            if (type.equals(contentType)) {
                isValidType = true;
                break;
            }
        }
        
        if (!isValidType) {
            throw new RuntimeException("Unsupported image format. Allowed: JPEG, PNG, GIF, WebP");
        }
    }

    private void validateVideoFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            throw new RuntimeException("Invalid video file type: " + contentType);
        }
        
        String[] allowedTypes = {"video/mp4", "video/webm", "video/ogg", "video/avi", "video/mov"};
        boolean isValidType = false;
        for (String type : allowedTypes) {
            if (type.equals(contentType)) {
                isValidType = true;
                break;
            }
        }
        
        if (!isValidType) {
            throw new RuntimeException("Unsupported video format. Allowed: MP4, WebM, OGG, AVI, MOV");
        }
    }

    @Override
    public Course createCourse(CourseDTO dto) {
        try {
            Course course = mapToEntity(dto);
            return courseRepo.save(course);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create course: " + e.getMessage(), e);
        }
    }

    @Override
    public Course updateCourse(Long id, CourseDTO dto) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));

        // Store old file names for cleanup
        String oldThumbnail = course.getThumbnail();
        String oldVideo = course.getVideoUrl();

        // Update basic fields
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setMrp(dto.getMrp());
        course.setDiscount(dto.getDiscount() != null ? dto.getDiscount() : BigDecimal.ZERO);
        course.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : false);
        course.setPrice(calculatePrice(dto.getMrp(), dto.getDiscount(), course.getIsFree()));
        course.setStatus(dto.getStatus());
        course.setUpdatedDate(LocalDateTime.now());

        SubCategory subCategory = subCategoryRepo.findById(dto.getSubcategoryId())
                .orElseThrow(() -> new RuntimeException("Subcategory not found with ID: " + dto.getSubcategoryId()));
        course.setSubcategory(subCategory);

        User instructor = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + dto.getUserId()));
        course.setInstructor(instructor);

        try {
            // Handle file updates
            if (dto.getThumbnail() != null && !dto.getThumbnail().isEmpty()) {
                validateImageFile(dto.getThumbnail());
                String newThumbnail = saveFile(dto.getThumbnail(), imageUploadDir, false);
                course.setThumbnail(newThumbnail);
                // Delete old thumbnail
                deleteFile(oldThumbnail, imageUploadDir);
            }

            if (dto.getVideo() != null && !dto.getVideo().isEmpty()) {
                validateVideoFile(dto.getVideo());
                System.out.println("Updating video, uploading to: " + videoUploadDir);
                String newVideo = saveFile(dto.getVideo(), videoUploadDir, true);
                course.setVideoUrl(newVideo);
                // Delete old video
                deleteFile(oldVideo, videoUploadDir);
            }
        } catch (IOException e) {
            throw new RuntimeException("File update failed: " + e.getMessage(), e);
        }

        return courseRepo.save(course);
    }

    @Override
    public Course updateCourseDetails(Long id, CourseDTO dto) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));

        // Update only non-file fields
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setMrp(dto.getMrp());
        course.setDiscount(dto.getDiscount() != null ? dto.getDiscount() : BigDecimal.ZERO);
        course.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : false);
        course.setPrice(calculatePrice(dto.getMrp(), dto.getDiscount(), course.getIsFree()));
        course.setStatus(dto.getStatus());
        course.setUpdatedDate(LocalDateTime.now());

        SubCategory subCategory = subCategoryRepo.findById(dto.getSubcategoryId())
                .orElseThrow(() -> new RuntimeException("Subcategory not found with ID: " + dto.getSubcategoryId()));
        course.setSubcategory(subCategory);

        User instructor = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + dto.getUserId()));
        course.setInstructor(instructor);

        return courseRepo.save(course);
    }

    @Override
    public Course updateThumbnail(Long id, MultipartFile thumbnail) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));

        String oldThumbnail = course.getThumbnail();

        try {
            if (thumbnail != null && !thumbnail.isEmpty()) {
                validateImageFile(thumbnail);
                String newThumbnail = saveFile(thumbnail, imageUploadDir, false);
                course.setThumbnail(newThumbnail);
                course.setUpdatedDate(LocalDateTime.now());
                
                Course savedCourse = courseRepo.save(course);
                
                // Delete old thumbnail after successful save
                deleteFile(oldThumbnail, imageUploadDir);
                
                return savedCourse;
            }
        } catch (IOException e) {
            throw new RuntimeException("Thumbnail update failed: " + e.getMessage(), e);
        }

        return course;
    }

    @Override
    public Course updateVideo(Long id, MultipartFile video) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));

        String oldVideo = course.getVideoUrl();

        try {
            if (video != null && !video.isEmpty()) {
                validateVideoFile(video);
                System.out.println("Updating video file, uploading to: " + videoUploadDir);
                String newVideo = saveFile(video, videoUploadDir, true);
                course.setVideoUrl(newVideo);
                course.setUpdatedDate(LocalDateTime.now());
                
                Course savedCourse = courseRepo.save(course);
                
                // Delete old video after successful save
                deleteFile(oldVideo, videoUploadDir);
                
                return savedCourse;
            }
        } catch (IOException e) {
            throw new RuntimeException("Video update failed: " + e.getMessage(), e);
        }

        return course;
    }

    @Override
    public void deleteCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setDeletedDate(LocalDateTime.now());
        courseRepo.save(course);
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    public List<Course> getAllCourses(int page, int size, String status, String search) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (status != null && search != null) {
            return courseRepo.findByStatusAndTitleContainingIgnoreCase(
                CourseStatus.valueOf(status), search, pageable).getContent();
        } else if (status != null) {
            return courseRepo.findByStatus(CourseStatus.valueOf(status), pageable).getContent();
        } else if (search != null) {
            return courseRepo.findByTitleContainingIgnoreCase(search, pageable).getContent();
        } else {
            return courseRepo.findAll(pageable).getContent();
        }
    }

    @Override
    public Course activateCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setActive(true);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course deactivateCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setActive(false);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course restoreCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));

        if (course.getDeletedDate() == null) {
            throw new RuntimeException("Course is already active.");
        }

        course.setDeletedDate(null);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course publishCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setStatus(CourseStatus.PUBLISHED);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course draftCourse(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setStatus(CourseStatus.DRAFT);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course makeCourseFree(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setIsFree(true);
        course.setPrice(BigDecimal.ZERO);
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    @Override
    public Course makeCoursePaid(Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        course.setIsFree(false);
        course.setPrice(calculatePrice(course.getMrp(), course.getDiscount(), false));
        course.setUpdatedDate(LocalDateTime.now());
        return courseRepo.save(course);
    }

    public Map<String, Object> getCourseStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCourses", courseRepo.count());
        stats.put("activeCourses", courseRepo.countByActiveTrue());
        stats.put("publishedCourses", courseRepo.countByStatus(CourseStatus.PUBLISHED));
        stats.put("draftCourses", courseRepo.countByStatus(CourseStatus.DRAFT));
        stats.put("freeCourses", courseRepo.countByIsFreeTrue());
        stats.put("paidCourses", courseRepo.countByIsFree(false));
        return stats;
    }
}