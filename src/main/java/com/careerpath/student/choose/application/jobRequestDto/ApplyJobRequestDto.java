package com.careerpath.student.choose.application.jobRequestDto;

public class ApplyJobRequestDto {
	
	private Long userId;
	
	private Long jobId;

	public ApplyJobRequestDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ApplyJobRequestDto(Long userId, Long jobId) {
		super();
		this.userId = userId;
		this.jobId = jobId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getJobId() {
		return jobId;
	}

	public void setJobId(Long jobId) {
		this.jobId = jobId;
	}
	
	
}
