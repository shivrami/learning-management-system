package com.rs.Learnin_Management_System.admin.repository;




import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rs.Learnin_Management_System.admin.entity.CourseChapterContent;
import com.rs.Learnin_Management_System.admin.entity.CourseModule;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseChapterContentRepository extends JpaRepository<CourseChapterContent, Long> {

    List<CourseChapterContent> findByModuleIdAndDeletedDateIsNull(Long moduleId);
    List<CourseChapterContent> findByModuleIdInAndDeletedDateIsNull(List<Long> moduleIds);


    // Find all contents by module ordered by sequence
    List<CourseChapterContent> findByModuleAndDeletedDateIsNullOrderBySequenceAsc(CourseModule module);
    
    // Find all contents by module id
    @Query("SELECT c FROM CourseChapterContent c WHERE c.module.id = :moduleId AND c.deletedDate IS NULL ORDER BY c.sequence ASC")
    List<CourseChapterContent> findByModuleIdOrderBySequence(@Param("moduleId") Long moduleId);
    
    // Find all contents for a course
    @Query("SELECT c FROM CourseChapterContent c WHERE c.module.course.id = :courseId AND c.deletedDate IS NULL ORDER BY c.module.sequence ASC, c.sequence ASC")
    List<CourseChapterContent> findByCourseIdOrderByModuleAndSequence(@Param("courseId") Long courseId);
    
    // Find free contents by course id
    @Query("SELECT c FROM CourseChapterContent c WHERE c.module.course.id = :courseId AND c.isFree  = true AND c.deletedDate IS NULL ORDER BY c.module.sequence ASC, c.sequence ASC")
    List<CourseChapterContent> findFreeByCourseId(@Param("courseId") Long courseId);
    
    // Count total contents in a course
    @Query("SELECT COUNT(c) FROM CourseChapterContent c WHERE c.module.course.id = :courseId AND c.deletedDate IS NULL")
    Long countByCourseIdLong(@Param("courseId") Long courseId);

   
    @Query("SELECT c FROM CourseChapterContent c WHERE c.module.id = :moduleId AND c.deletedDate IS NULL ORDER BY c.sequence")
    List<CourseChapterContent> findActiveByModuleIdOrderBySequence(@Param("moduleId") Long moduleId);
    
    
	List<CourseChapterContent> findByModuleId(Long id);
	
	
	// Add these methods to your existing CourseChapterContentRepository

	/**
	 * Count total content in a course
	 */
	@Query("SELECT COUNT(ccc) FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId")
	long countByCourseId(@Param("courseId") Long courseId);

	/**
	 * Count total content in a module
	 */
	@Query("SELECT COUNT(ccc) FROM CourseChapterContent ccc WHERE ccc.module.id = :moduleId")
	long countByModuleId(@Param("moduleId") Long moduleId);

	/**
	 * Find all content in a course ordered by module sequence and content sequence
	 */
	@Query("SELECT ccc FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId " +
	       "ORDER BY cm.sequence ASC, ccc.sequence ASC")
	List<CourseChapterContent> findByCourseIdOrderBySequence(@Param("courseId") Long courseId);

	/**
	 * Find next content after a specific content in the same course
	 */
	@Query("SELECT ccc FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId AND " +
	       "((cm.sequence = :moduleSequence AND ccc.sequence > :contentSequence) OR " +
	       "(cm.sequence > :moduleSequence)) " +
	       "ORDER BY cm.sequence ASC, ccc.sequence ASC " +
	       "LIMIT 1")
	Optional<CourseChapterContent> findNextContentInCourse(
	    @Param("courseId") Long courseId, 
	    @Param("moduleSequence") Integer moduleSequence, 
	    @Param("contentSequence") Integer contentSequence);

	/**
	 * Find previous content before a specific content in the same course
	 */
	@Query("SELECT ccc FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId AND " +
	       "((cm.sequence = :moduleSequence AND ccc.sequence < :contentSequence) OR " +
	       "(cm.sequence < :moduleSequence)) " +
	       "ORDER BY cm.sequence DESC, ccc.sequence DESC " +
	       "LIMIT 1")
	Optional<CourseChapterContent> findPreviousContentInCourse(
	    @Param("courseId") Long courseId, 
	    @Param("moduleSequence") Integer moduleSequence, 
	    @Param("contentSequence") Integer contentSequence);

	/**
	 * Find all video content in a course
	 */
	@Query("SELECT ccc FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId AND LOWER(ccc.fileType) = 'video' " +
	       "ORDER BY cm.sequence ASC, ccc.sequence ASC")
	List<CourseChapterContent> findVideoContentByCourseId(@Param("courseId") Long courseId);

	/**
	 * Find all free content in a course
	 */
	@Query("SELECT ccc FROM CourseChapterContent ccc " +
	       "JOIN CourseModule cm ON ccc.module.id = cm.id " +
	       "WHERE cm.course.id = :courseId AND ccc.isFree  = true " +
	       "ORDER BY cm.sequence ASC, ccc.sequence ASC")
	List<CourseChapterContent> findFreeContentByCourseId(@Param("courseId") Long courseId);
	List<CourseChapterContent> findByFilePath(String filePath);
}