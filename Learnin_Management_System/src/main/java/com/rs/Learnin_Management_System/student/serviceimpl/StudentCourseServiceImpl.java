package com.rs.Learnin_Management_System.student.serviceimpl;


import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.admin.entity.Category;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.admin.repository.CourseModuleRepository;
import com.rs.Learnin_Management_System.admin.repository.CategoryRepository;
import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.dto.StudentCourseDTO;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.entity.Role;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;
import com.rs.Learnin_Management_System.student.entity.StudentFavorites;
import com.rs.Learnin_Management_System.repository.UserRepository;
import com.rs.Learnin_Management_System.student.repository.StudentEnrollmentRepository;
import com.rs.Learnin_Management_System.student.repository.StudentFavoritesRepository;
import com.rs.Learnin_Management_System.student.service.StudentCourseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentCourseServiceImpl implements StudentCourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentEnrollmentRepository studentEnrollmentRepository;

    @Autowired
    private StudentFavoritesRepository studentFavoritesRepository;

    @Override
    public StudentCourseDTO getCourseDetails(Long id) {
        Optional<Course> courseOpt = courseRepository.findById(id);
        if (courseOpt.isEmpty()) {
            return null;
        }

        Course course = courseOpt.get();
        return convertToStudentCourseDTO(course);
    }

    @Override
    public List<StudentCourseDTO> getAllAvailableCourses() {
        List<Course> courses = courseRepository.findAll();
        return courses.stream()
                .map(this::convertToStudentCourseDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<StudentCourseDTO> filterCourses(String categoryName, Boolean isFree) {
//        List<Course> courses;
//        
//        if (categoryName != null && isFree != null) {
//            courses = courseRepository.findByCategoryNameAndIsFree(categoryName, isFree);
//        } else if (categoryName != null) {
//            courses = courseRepository.findByCategoryName(categoryName);
//        } else if (isFree != null) {
//            courses = courseRepository.findByIsFree(isFree);
//        } else {
//            courses = courseRepository.findAll();
//        }
//
//        return courses.stream()
//                .map(this::convertToStudentCourseDTO)
//                .collect(Collectors.toList());
//    }

    @Override
    public List<StudentCourseDTO> getCoursesPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> coursePage = courseRepository.findAll(pageable);
        
        return coursePage.getContent().stream()
                .map(this::convertToStudentCourseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void addToFavorites(Long studentId, Long courseId) {
        User student = userRepository.findByIdAndRole(studentId, Role.STUDENT)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Check if already in favorites
        boolean exists = studentFavoritesRepository.existsByUserIdAndCourseId(studentId, courseId);
        if (!exists) {
            StudentFavorites favorite = new StudentFavorites();
            favorite.setUserId(studentId);
            favorite.setCourseId(courseId);
            favorite.setAddedDate(LocalDateTime.now());
            studentFavoritesRepository.save(favorite);
        }
    }

    @Override
    public void removeFromFavorites(Long studentId, Long courseId) {
        studentFavoritesRepository.deleteByUserIdAndCourseId(studentId, courseId);
    }

    @Override
    public List<StudentCourseDTO> getFavoriteCourses(Long studentId) {
        List<StudentFavorites> favorites = studentFavoritesRepository.findByUserId(studentId);
        return favorites.stream()
                .map(favorite -> {
                    Course course = courseRepository.findById(favorite.getCourseId())
                            .orElse(null);
                    if (course != null) {
                        StudentCourseDTO dto = convertToStudentCourseDTO(course);
                        dto.setIsFavorite(true);
                        return dto;
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseModuleDTO> getCourseModules(Long courseId, String email) {
        // Verify user is enrolled in the course
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        boolean isEnrolled = studentEnrollmentRepository.existsByStudentAndCourse(student, course);
        if (!isEnrolled) {
            throw new RuntimeException("Student not enrolled in this course");
        }

        List<CourseModule> modules = courseModuleRepository.findByCourseIdOrderBySequence(courseId);
        return modules.stream()
                .map(this::convertToModuleDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isUserEnrolledInModule(String email, Long moduleId) {
        try {
            User student = userRepository.findByEmail(email)
                    .orElse(null);
            if (student == null) {
                return false;
            }

            CourseModule module = courseModuleRepository.findById(moduleId)
                    .orElse(null);
            if (module == null) {
                return false;
            }

            return studentEnrollmentRepository.existsByStudentAndCourse(student, module.getCourse());
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean enrollInCourse(String email, Long courseId, EnrollmentRequestDTO enrollmentRequest) {
        try {
            User student = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            // Check if already enrolled
            boolean alreadyEnrolled = studentEnrollmentRepository.existsByStudentAndCourse(student, course);
            if (alreadyEnrolled) {
                return false;
            }

            // Create enrollment
            StudentEnrollment enrollment = new StudentEnrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollment.setPaymentStatus(StudentEnrollment.PaymentStatus.COMPLETED);
            enrollment.setProgress(0);
            enrollment.setIsCompleted(false);

            if (enrollmentRequest != null) {
                enrollment.setPaymentMethod(enrollmentRequest.getPaymentMethod());
                enrollment.setFinalAmount(enrollmentRequest.getAmount());
                enrollment.setCouponCode(enrollmentRequest.getCouponCode());
            }

            studentEnrollmentRepository.save(enrollment);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Enrollment failed: " + e.getMessage());
        }
    }

    @Override
    public boolean isUserEnrolled(String email, Long courseId) {
        try {
            User student = userRepository.findByEmail(email)
                    .orElse(null);
            if (student == null) {
                return false;
            }
            
            Course course = courseRepository.findById(courseId)
                    .orElse(null);
            if (course == null) {
                return false;
            }

            return studentEnrollmentRepository.existsByStudentAndCourse(student, course);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public List<StudentCourseDTO> getEnrolledCourses(String email) {
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<StudentEnrollment> enrollments = studentEnrollmentRepository.findByStudentOrderByEnrolledAtDesc(student);
        return enrollments.stream()
                .map(enrollment -> {
                    StudentCourseDTO dto = convertToStudentCourseDTO(enrollment.getCourse());
                    dto.setIsEnrolled(true);
                    dto.setProgressPercentage(enrollment.getProgressPercentage());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentCourseDTO> filterCoursesAdvanced(String categoryName, Boolean isFree, 
            String difficulty, String searchTerm, Double minRating) {
        
        List<Course> courses = courseRepository.findAll();
        
        return courses.stream()
//                .filter(course -> categoryName == null || 
//                        (course.getCategory() != null && course.getCategory().getName().equalsIgnoreCase(categoryName)))
                .filter(course -> isFree == null || course.getIsFree().equals(isFree))
//                .filter(course -> difficulty == null || 
//                        (course.getDifficultyLevel() != null && course.getDifficultyLevel().equalsIgnoreCase(difficulty)))
                .filter(course -> searchTerm == null || 
                        course.getTitle().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        course.getDescription().toLowerCase().contains(searchTerm.toLowerCase()))
//                .filter(course -> minRating == null || 
//                        (course.getRating() != null && course.getRating() >= minRating))
                .map(this::convertToStudentCourseDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<StudentCourseDTO> getFeaturedCourses(int limit) {
//        Pageable pageable = PageRequest.of(0, limit);
//        // Get courses with highest ratings or most enrollments
//        Page<Course> courses = courseRepository.findTop10ByOrderByRatingDescTotalStudentsDesc(pageable);
//        
//        return courses.getContent().stream()
//                .map(this::convertToStudentCourseDTO)
//                .collect(Collectors.toList());
//    }

//    @Override
//    public List<Map<String, Object>> getCourseCategories() {
//        List<Category> categories = categoryRepository.findAll();
//        
//        return categories.stream()
//                .map(category -> {
//                    Map<String, Object> categoryMap = new HashMap<>();
//                    categoryMap.put("id", category.getId());
//                    categoryMap.put("name", category.getName());
//                  
//                    
//                    // Count courses in this category
//                    long courseCount = courseRepository.countByCategoryId(category.getId());
//                    categoryMap.put("courseCount", courseCount);
//                    
//                    return categoryMap;
//                })
//                .collect(Collectors.toList());
//    }

    @Override
    public List<StudentCourseDTO> searchCourses(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> courses = courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                query, query, pageable);
        
        return courses.getContent().stream()
                .map(this::convertToStudentCourseDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<StudentCourseDTO> getSimilarCourses(Long courseId, int limit) {
//        Course course = courseRepository.findById(courseId)
//                .orElseThrow(() -> new RuntimeException("Course not found"));
//        
//        Pageable pageable = PageRequest.of(0, limit);
////        List<Course> similarCourses = courseRepository.findByCategoryIdAndIdNot(
////                course.getCategory().getId(), courseId, pageable);
////        
////        return similarCourses.stream()
////                .map(this::convertToStudentCourseDTO)
////                .collect(Collectors.toList());
//    }

    @Override
    public Map<String, Object> getCourseStats(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEnrollments", studentEnrollmentRepository.countByCourse(course));
        stats.put("completedEnrollments", studentEnrollmentRepository.countByCourseAndIsCompletedTrue(course));
        stats.put("totalModules", courseModuleRepository.countByCourseId(courseId));
//        stats.put("averageRating", course.getRating());
//        stats.put("totalReviews", course.getTotalReviews());
        stats.put("createdDate", course.getCreatedDate());
        
        return stats;
    }

    @Override
    public Map<String, Object> checkCourseAccess(String email, Long courseId) {
        Map<String, Object> accessInfo = new HashMap<>();
        
        try {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            
            User student = userRepository.findByEmail(email)
                    .orElse(null);
            
            if (student == null) {
                accessInfo.put("hasAccess", false);
                accessInfo.put("reason", "Student not found");
                return accessInfo;
            }
            
            boolean isEnrolled = studentEnrollmentRepository.existsByStudentAndCourse(student, course);
            boolean isFree = course.getIsFree();
            
            if (isEnrolled || isFree) {
                accessInfo.put("hasAccess", true);
                accessInfo.put("reason", isEnrolled ? "Enrolled" : "Free course");
                accessInfo.put("isEnrolled", isEnrolled);
                accessInfo.put("isFree", isFree);
            } else {
                accessInfo.put("hasAccess", false);
                accessInfo.put("reason", "Course requires enrollment");
                accessInfo.put("isEnrolled", false);
                accessInfo.put("isFree", false);
                accessInfo.put("price", course.getPrice());
            }
            
        } catch (Exception e) {
            accessInfo.put("hasAccess", false);
            accessInfo.put("reason", "Error: " + e.getMessage());
        }
        
        return accessInfo;
    }

    // Helper methods
    private StudentCourseDTO convertToStudentCourseDTO(Course course) {
        StudentCourseDTO dto = new StudentCourseDTO();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setPrice(course.getPrice());
        dto.setThumbnail(course.getThumbnail());
        dto.setIsFree(course.getIsFree());
        dto.setVideoUrl(course.getVideoUrl());
//        dto.setDifficultyLevel(course.getDifficultyLevel());
//        dto.setRating(course.getRating());
//        dto.setTotalReviews(course.getTotalReviews());
//        dto.setTotalStudents(course.getTotalStudents());
//        dto.setDuration(course.getDuration());
        dto.setCreatedDate(course.getCreatedDate());
        
        // Set instructor name
        if (course.getInstructor() != null) {
            dto.setInstructorName(course.getInstructor().getFullname());
        }
        
//        // Set category name
//        if (course.getCategory() != null) {
//            dto.setCategoryName(course.getCategory().getName());
//        }
//        
        // Default values for enrollment status (will be set by calling methods if needed)
        dto.setIsEnrolled(false);
        dto.setIsFavorite(false);
        dto.setProgressPercentage(0.0);
        
        return dto;
    }
    
    private CourseModuleDTO convertToModuleDTO(CourseModule module) {
        CourseModuleDTO dto = new CourseModuleDTO();
        dto.setId(module.getId());
        dto.setTitle(module.getTitle());
        dto.setDetails(module.getDetails());
        dto.setSerialnumber(module.getSequence());
        dto.setIsFree(module.getIsFree());
        dto.setSequence(module.getSequence());
        dto.setCourseId(module.getCourse().getId());
        dto.setContentCount(module.getContentCount());
        dto.setTotalLength(module.getTotalLength());
        
        return dto;
    }

	@Override
	public List<StudentCourseDTO> getSimilarCourses(Long courseId, int limit) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<StudentCourseDTO> getFeaturedCourses(int limit) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<StudentCourseDTO> filterCourses(String categoryName, Boolean isFree) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Map<String, Object>> getCourseCategories() {
		// TODO Auto-generated method stub
		return null;
	}
}