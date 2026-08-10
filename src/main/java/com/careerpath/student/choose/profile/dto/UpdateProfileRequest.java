package com.careerpath.student.choose.profile.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
	
	//Personal
	private String name;
	private String phone;
	private String gender;
	private String dateOfBirth;
	private String city;
	private String state;
	
	// Academic
	private String college;
	private String branch;
	private String yearOfStudy;
	private String cgpa;
	private String passingYear;
	
	// Career
	private String careerGoal;
	private String skills;
	private String linkedinUrl;
	private String githubUrl;
	private String portfolioUrl;

}
