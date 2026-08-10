package com.careerpath.student.choose.application.dto;

public class ApplicationDto {
	
	private Long applicationId;
	
	private String status;
	
	private String message;

	public ApplicationDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ApplicationDto(Long applicationId, String status, String message) {
		super();
		this.applicationId = applicationId;
		this.status = status;
		this.message = message;
	}

	public Long getApplicationId() {
		return applicationId;
	}

	public void setApplicationId(Long applicationId) {
		this.applicationId = applicationId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
	
	
	
}
