package com.careerpath.student.choose.resume.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysisResponseDto {
	
	private Integer atsScore;
	
	private String feedback;
	
	private String recomendedRole;
	
	private String  missingSkills;
	
	
}
