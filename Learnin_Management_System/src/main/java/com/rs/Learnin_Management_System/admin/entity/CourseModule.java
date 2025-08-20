package com.rs.Learnin_Management_System.admin.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs.Learnin_Management_System.baseEntity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "course_modul")
@Data
@Where(clause = "deleted_date IS NULL")
public class CourseModule extends BaseEntity {

    private String title;

    @Column(name = "content_count")
    private Integer contentCount;

    private String totalLength;  // in minutes or HH:MM:SS format

    private Boolean isFree = true;

    private String details;

    @Column(name = "serial_number")
    private Integer  serialNumber;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    @JsonIgnore
    private Course course;
    
    private Integer sequence; 

	public void setSequence(Integer sequence) {
		// TODO Auto-generated method stub
		
	}
}
