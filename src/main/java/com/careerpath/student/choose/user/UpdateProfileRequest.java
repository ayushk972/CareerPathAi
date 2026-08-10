package com.careerpath.student.choose.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@AllArgsConstructor
public class UpdateProfileRequest {
	
	private String name;
	private String college;
	private String branch;
	private String yearOfStudy;
	private String careerGoal;
	private String profileImage;
	
	
	
	

}
