package com.careerpath.student.choose.resume.dto;

public class ResumeUploadRequestDto {

	private Long userId;
	
	private String fileName;
	
	private String filePath;
	
	private String targetRole;

	public ResumeUploadRequestDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ResumeUploadRequestDto(Long userId, String fileName, String filePath, String targetRole) {
		super();
		this.userId = userId;
		this.fileName = fileName;
		this.filePath = filePath;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getTargetRole() {
		return targetRole;
	}

	public void setTargetRole(String targetRole) {
		this.targetRole = targetRole;
	}

	
	
	
	
}
