package com.careerpath.student.choose.profile;

import java.time.LocalDateTime;

import com.careerpath.student.choose.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "profiles")
@Data
public class Profile {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne
	@JoinColumn(name = "user_id", nullable = false, unique = true)
	private User user;
	
	//Personal Details
	private String phone;
	private String gender;
	private String dateOfBirth;
	private String city;
	private String state;
	
	//Academic Details
	private String college;
	private String branch;
	private String yearOfStudy;
	private String cgpa;
	private String passingYear;
	
	// Career Details
	private String careerGoal;
	@Column(columnDefinition = "TEXT")
	private String skills;
	private String linkedinUrl;
	private String githubUrl;
	private String portfolioUrl;
	
	//Profile completion tracking 
	private Integer profileCompletion;
	
	@Column(updatable = false)
	private LocalDateTime createdAt;
	
	private LocalDateTime updatedAt;
	
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
		profileCompletion = 0;
	}
	
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
	
	
}
