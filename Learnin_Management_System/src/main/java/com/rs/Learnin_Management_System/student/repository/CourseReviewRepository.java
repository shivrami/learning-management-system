package com.rs.Learnin_Management_System.student.repository;

import com.rs.Learnin_Management_System.student.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {

    List<CourseReview> findByCourseIdOrderByCreatedDateDesc(Long courseId);

    Optional<CourseReview> findByUserIdAndCourseId(Long userId, Long courseId);

    @Query("SELECT AVG(r.rating) FROM CourseReview r WHERE r.courseId = :courseId")
    Double getAverageRatingByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(r) FROM CourseReview r WHERE r.courseId = :courseId")
    Integer getTotalReviewsByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(r) FROM CourseReview r WHERE r.courseId = :courseId AND r.rating = :rating")
    Integer getReviewCountByRating(@Param("courseId") Long courseId, @Param("rating") Integer rating);
}