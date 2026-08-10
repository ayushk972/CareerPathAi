package com.careerpath.student.choose.user;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(nullable = false, length = 100)
	private String name;
	
	@Column(nullable = false, unique = true, length = 150)
	private String email;
	
	@Column(nullable = true, length = 255)
	private String password;

	@Column(nullable = false, length = 50)
	@Enumerated(EnumType.STRING)
	@Builder.Default
	private AuthProvider provider = AuthProvider.LOCAL;

	@Column
	private String college;

	@Column
	private String branch;

	@Column(name = "year_of_study")
	private String yearOfStudy;

	@Column(name = "career_goal")
	private String careerGoal;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	
	
	
}
