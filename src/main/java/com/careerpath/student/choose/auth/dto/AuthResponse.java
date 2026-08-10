package com.careerpath.student.choose.auth.dto;

import com.careerpath.student.choose.user.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {

	private String token;
	private String name;
	private String email;
	private Role role;
	private String message;
}
