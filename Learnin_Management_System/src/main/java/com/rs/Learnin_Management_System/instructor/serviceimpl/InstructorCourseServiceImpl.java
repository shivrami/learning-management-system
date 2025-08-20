package com.rs.Learnin_Management_System.instructor.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rs.Learnin_Management_System.admin.dto.CourseDTO;
import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.SubCategory;
import com.rs.Learnin_Management_System.admin.repository.CourseRepository;
import com.rs.Learnin_Management_System.admin.repository.SubCategoryRepository;
import com.rs.Learnin_Management_System.entity.Role;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.instructor.service.InstructorCourseService;
import com.rs.Learnin_Management_System.repository.UserRepository;

@Service
public class InstructorCourseServiceImpl implements InstructorCourseService {

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private SubCategoryRepository subcategoryRepo;

    @Autowired
    private UserRepository userRepo;

    @Override
    public List<Course> getMyCourses(Long instructorId) {
        return courseRepo.findByInstructorIdAndDeletedDateIsNull(instructorId);
    }

    @Override
    public Course createCourse(CourseDTO dto) {
        SubCategory sub = subcategoryRepo.findById(dto.getSubcategoryId())
            .orElseThrow(() -> new RuntimeException("Subcategory not found"));

      
        Course course = new Course();
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setMrp(dto.getMrp());
        course.setDiscount(dto.getDiscount());
        course.setPrice(dto.getPrice());
     
        course.setIsFree(dto.getIsFree());
        course.setSubcategory(sub);
     //   course.setInstructor(instructor);

        return courseRepo.save(course);
    }

    @Override
    public Course updateCourse(Long id, CourseDTO dto) {
        Course course = courseRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        SubCategory sub = subcategoryRepo.findById(dto.getSubcategoryId())
            .orElseThrow(() -> new RuntimeException("Subcategory not found"));

        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setMrp(dto.getMrp());
        course.setDiscount(dto.getDiscount());
        course.setPrice(dto.getPrice());
       
        course.setIsFree(dto.getIsFree());
        course.setSubcategory(sub);

        return courseRepo.save(course);
    }

    @Override
    public void deleteCourse(Long id) {
        Course course = courseRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setDeletedDate(LocalDateTime.now());
        courseRepo.save(course);
    }

    @Override
    public Course restoreCourse(Long id) {
        Course course = courseRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setDeletedDate(null);
        return courseRepo.save(course);
    }

	@Override
	public Course activateCourse(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Course deactivateCourse(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Course publishCourse(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Course draftCourse(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Course> getAllCourses() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Course> getActiveCourses() {
		// TODO Auto-generated method stub
		return null;
	}
}
