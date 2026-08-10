package com.careerpath.student.choose.resume.dto;

public class ResumeResponseDto {
	
	private Long resumeId;
	
	private Integer atsScore;
	
	private String feedback;
	
	private String recomendedRole;
	
	private String missingSkills;
	
	private String presentSkills;

	public ResumeResponseDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ResumeResponseDto(Long resumeId, Integer atsScore, String feedback, String recomendedRole,
			String missingSkills) {
		super();
		this.resumeId = resumeId;
		this.atsScore = atsScore;
		this.feedback = feedback;
		this.recomendedRole = recomendedRole;
		this.missingSkills = missingSkills;
	}

	public ResumeResponseDto(Long resumeId, Integer atsScore, String feedback, String recomendedRole,
			String missingSkills, String presentSkills) {
		super();
		this.resumeId = resumeId;
		this.atsScore = atsScore;
		this.feedback = feedback;
		this.recomendedRole = recomendedRole;
		this.missingSkills = missingSkills;
		this.presentSkills = presentSkills;
	}

	public Long getResumeId() {
		return resumeId;
	}

	public void setResumeId(Long resumeId) {
		this.resumeId = resumeId;
	}

	public Integer getAtsScore() {
		return atsScore;
	}

	public void setAtsScore(Integer atsScore) {
		this.atsScore = atsScore;
	}

	public String getFeedback() {
		return feedback;
	}

	public void setFeedback(String feedback) {
		this.feedback = feedback;
	}

	public String getRecomendedRole() {
		return recomendedRole;
	}

	public void setRecomendedRole(String recomendedRole) {
		this.recomendedRole = recomendedRole;
	}

	public String getMissingSkills() {
		return missingSkills;
	}

	public void setMissingSkills(String missingSkills) {
		this.missingSkills = missingSkills;
	}

	public String getPresentSkills() {
		return presentSkills;
	}

	public void setPresentSkills(String presentSkills) {
		this.presentSkills = presentSkills;
	}
}
