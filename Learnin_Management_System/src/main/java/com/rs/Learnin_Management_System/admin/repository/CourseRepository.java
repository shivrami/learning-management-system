package com.rs.Learnin_Management_System.admin.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.enums.CourseStatus;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByDeletedDateIsNull(); 
    List<Course> findByInstructorIdAndDeletedDateIsNull(Long instructorId);
	Slice<Course> findByStatusAndTitleContainingIgnoreCase(CourseStatus valueOf, String search, Pageable pageable);
	Slice<Course> findByStatus(CourseStatus valueOf, Pageable pageable);
	Slice<Course> findByTitleContainingIgnoreCase(String search, Pageable pageable);
	Course countByActiveTrue();
	Course countByStatus(CourseStatus published);
	Course countByIsFreeTrue();
	Course countByIsFree(boolean b);

    List<Course> findByActiveTrue();

    Optional<Course> findByIdAndActiveTrue(Long id);

    List<Course> findByActiveTrueAndStatus(CourseStatus status);

  //  List<Course> findBySubcategoryNameContainingIgnoreCaseAndActiveTrue(String categoryName);

    List<Course> findByIsFreeAndActiveTrue(Boolean isFree);

  //  List<Course> findBySubcategoryNameContainingIgnoreCaseAndIsFreeAndActiveTrue(String categoryName, Boolean isFree);

    Page<Course> findByActiveTrue(Pageable pageable);
	//List<Course> findBySubcategoryNameContainingIgnoreCaseAndIsFreeAndActiveTrueAndStatus(String categoryName,
	//		Boolean isFree, CourseStatus published);
	//List<Course> findBySubcategoryNameContainingIgnoreCaseAndActiveTrueAndStatus(String categoryName,
	// published);
	List<Course> findByIsFreeAndActiveTrueAndStatus(Boolean isFree, CourseStatus published);
	Page<Course> findByActiveTrueAndStatus(CourseStatus published, Pageable pageable);
	//List<Course> findByCategoryNameAndIsFree(String categoryName, Boolean isFree);
	//List<Course> findByCategoryName(String categoryName);
	List<Course> findByIsFree(Boolean isFree);
	//Page<Course> findTop10ByOrderByRatingDescTotalStudentsDesc(Pageable pageable);
//	long countByCategoryId(Long id);
	Page<Course> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String query, String query2,Pageable pageable);


}
