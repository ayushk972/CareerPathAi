package com.careerpath.student.choose.profile.dto;

import java.time.LocalDateTime;

import com.careerpath.student.choose.user.Role;

import lombok.Data;

@Data
public class ProfileResponse {
	
	//From User Table
	private Integer userId;
	private String name;
	private String email;
	private Role role;
	
	//From Profile Table
	private String phone;
	private String gender;
	private String dateOfBirth;
	private String city;
	private String state;
	private String college;
	private String branch;
	private String yearOfStudy;
	private String cgpa;
	private String passingYear;
	private String careerGoal;
	private String skills;
	private String linkedinUrl;
	private String githubUrl;
	private String portfolioUrl;
	private Integer profileCompletion;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}
