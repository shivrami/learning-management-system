package com.rs.Learnin_Management_System.student.service;

import com.rs.Learnin_Management_System.admin.dto.CourseModuleDTO;
import com.rs.Learnin_Management_System.student.dto.EnrollmentRequestDTO;
import com.rs.Learnin_Management_System.student.dto.StudentCourseDTO;

import java.util.List;
import java.util.Map;

public interface StudentCourseService {
	// Existing methods
    StudentCourseDTO getCourseDetails(Long id);
    List<StudentCourseDTO> getAllAvailableCourses();
    List<StudentCourseDTO> filterCourses(String categoryName, Boolean isFree);
    List<StudentCourseDTO> getCoursesPaginated(int page, int size);
    void addToFavorites(Long studentId, Long courseId);
    void removeFromFavorites(Long studentId, Long courseId);
    List<StudentCourseDTO> getFavoriteCourses(Long studentId);

    // New methods needed by the controller
    List<CourseModuleDTO> getCourseModules(Long courseId, String email);
    boolean isUserEnrolledInModule(String email, Long moduleId);
    boolean enrollInCourse(String email, Long courseId, EnrollmentRequestDTO enrollmentRequest);
    boolean isUserEnrolled(String email, Long courseId);
    List<StudentCourseDTO> getEnrolledCourses(String email);
    List<StudentCourseDTO> filterCoursesAdvanced(String categoryName, Boolean isFree, String difficulty, String searchTerm, Double minRating);
    List<StudentCourseDTO> getFeaturedCourses(int limit);
    List<Map<String, Object>> getCourseCategories();
    List<StudentCourseDTO> searchCourses(String query, int page, int size);
    List<StudentCourseDTO> getSimilarCourses(Long courseId, int limit);
    Map<String, Object> getCourseStats(Long courseId);
    Map<String, Object> checkCourseAccess(String email, Long courseId);

}
