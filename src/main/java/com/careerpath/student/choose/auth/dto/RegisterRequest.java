package com.careerpath.student.choose.auth.dto;

import com.careerpath.student.choose.user.Role;

import lombok.Data;

@Data
public class RegisterRequest {
	
	private String name;
	private String email;
	private String password;
	private String college;
	private String branch;
	private String yearOfStudy;
	private String careerGoal;
	private Role role;
	
}
