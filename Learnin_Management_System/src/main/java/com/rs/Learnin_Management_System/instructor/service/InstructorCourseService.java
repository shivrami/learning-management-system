package com.rs.Learnin_Management_System.instructor.service;

import java.util.List;
import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;

public interface InstructorCourseService {
    Course createCourse(CourseDTO dto);
    Course updateCourse(Long id, CourseDTO dto);

    void deleteCourse(Long id);
    Course restoreCourse(Long id);
    Course activateCourse(Long id);
    Course deactivateCourse(Long id);
    Course publishCourse(Long id);
    Course draftCourse(Long id);
    
    List<Course> getAllCourses();
    List<Course> getActiveCourses();
	List<Course> getMyCourses(Long instructorId);
}