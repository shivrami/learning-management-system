package com.rs.Learnin_Management_System.student.repository;


import com.rs.Learnin_Management_System.admin.entity.Course;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;
import com.rs.Learnin_Management_System.entity.User;
import com.rs.Learnin_Management_System.student.entity.StudentEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Repository
public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, Long> {
    
    // Check if student is already enrolled in a course
    Optional<StudentEnrollment> findByStudentAndCourse(User student, Course course);
    
    // Find all enrollments by student
    List<StudentEnrollment> findByStudentOrderByEnrolledAtDesc(User student);
    
    // Find all enrollments by course
    List<StudentEnrollment> findByCourseOrderByEnrolledAtDesc(Course course);
    
    // Find completed enrollments by student
    List<StudentEnrollment> findByStudentAndIsCompletedTrueOrderByCompletedAtDesc(User student);
    
    // Find active enrollments by student (not completed)
    List<StudentEnrollment> findByStudentAndIsCompletedFalseOrderByEnrolledAtDesc(User student);
    
    // Count total enrollments for a course
    Long countByCourse(Course course);
    
    // Count completed enrollments for a course
    Long countByCourseAndIsCompletedTrue(Course course);
    
    // Find enrollments by payment status
    List<StudentEnrollment> findByPaymentStatusOrderByEnrolledAtDesc(StudentEnrollment.PaymentStatus paymentStatus);
    
    // Find enrollments with coupon usage
    List<StudentEnrollment> findByCouponCodeIsNotNullOrderByEnrolledAtDesc();
    

    @Query("SELECT e FROM StudentEnrollment e WHERE e.student.id = :studentId ORDER BY e.enrolledAt DESC")
    Page<StudentEnrollment> findByStudentIdWithPagination(@Param("studentId") Long studentId, Pageable pageable);

    @Query("SELECT e FROM StudentEnrollment e WHERE e.enrolledAt BETWEEN :startDate AND :endDate ORDER BY e.enrolledAt DESC")
    List<StudentEnrollment> findByEnrollmentDateRange(@Param("startDate") LocalDateTime startDate, 
                                                       @Param("endDate") LocalDateTime endDate);

    @Query("SELECT e.student, COUNT(e) as totalEnrollments, " +
           "SUM(CASE WHEN e.isCompleted = true THEN 1 ELSE 0 END) as completedEnrollments " +
           "FROM StudentEnrollment e GROUP BY e.student " +
           "ORDER BY (SUM(CASE WHEN e.isCompleted = true THEN 1 ELSE 0 END) * 1.0 / COUNT(e)) DESC")
    List<Object[]> findTopPerformingStudents(Pageable pageable);

    @Query("SELECT e.course, COUNT(e) as enrollmentCount FROM StudentEnrollment e " +
           "GROUP BY e.course ORDER BY COUNT(e) DESC")
    List<Object[]> findMostPopularCourses(Pageable pageable);

    @Query("SELECT SUM(e.finalAmount) FROM StudentEnrollment e WHERE e.paymentStatus = 'COMPLETED'")
    Optional<java.math.BigDecimal> calculateTotalRevenue();

    @Query("SELECT SUM(e.finalAmount) FROM StudentEnrollment e WHERE e.course.id = :courseId AND e.paymentStatus = 'COMPLETED'")
    Optional<java.math.BigDecimal> calculateCourseRevenue(@Param("courseId") Long courseId);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM StudentEnrollment e " +
           "WHERE e.student.id = :studentId AND e.course.id = :courseId AND e.paymentStatus = 'COMPLETED'")
    Boolean hasStudentAccessToCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

	boolean existsByStudentAndCourse(User user, Course course);

	List<StudentEnrollment> findAllEnrolledCoursesByStudentId(Long studentId);

	//boolean existsByStudentIdAndCourseIdAndCompleted(Long studentId, Long courseId);
	
	Optional<StudentEnrollment> findByStudentIdAndCourseIdAndIsCompletedTrue(Long studentId, Long courseId);

	boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

	@Query("SELECT e FROM StudentEnrollment e WHERE e.student.id = :studentId AND e.course.id = :courseId AND e.paymentStatus = 'COMPLETED'")
	Optional<StudentEnrollment> findCompletedPaidEnrollment(@Param("studentId") Long studentId, @Param("courseId") Long courseId);


}