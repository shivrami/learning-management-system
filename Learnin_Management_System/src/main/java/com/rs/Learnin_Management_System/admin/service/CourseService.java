package com.rs.Learnin_Management_System.admin.service;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

public interface CourseService {

    Course createCourse(CourseDTO courseDTO);

    Course updateCourse(Long courseId, CourseDTO courseDTO);

    void deleteCourse(Long courseId);

    Course getCourseById(Long courseId);

    List<Course> getAllCourses();

    Course activateCourse(Long courseId);

    Course deactivateCourse(Long courseId);
    Course restoreCourse(Long id);
    Course publishCourse(Long id);
    Course draftCourse(Long id);
    Course makeCourseFree(Long id);
    Course makeCoursePaid(Long id);
  //  List<Course> getActiveCourses();

	Course updateThumbnail(Long id, MultipartFile thumbnail);

	Course updateVideo(Long id, MultipartFile video);

	Course updateCourseDetails(Long id, CourseDTO dto);

	Map<String, Object> getCourseStatistics();

	List<Course> getAllCourses(int page, int size, String status, String search);

}
