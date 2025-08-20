package com.rs.Learnin_Management_System.student.repository;

import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.student.entity.StudentFavorites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentFavoritesRepository extends JpaRepository<StudentFavorites, Long> {

    List<StudentFavorites> findByUserId(Long userId);

    Optional<StudentFavorites> findByUserIdAndCourseId(Long userId, Long courseId);

    void deleteByUserIdAndCourseId(Long userId, Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

	
}