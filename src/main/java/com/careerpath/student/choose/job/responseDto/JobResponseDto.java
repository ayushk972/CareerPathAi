package com.careerpath.student.choose.job.responseDto;

public class JobResponseDto {

	private String title;
	
	private String company;
	
	private String location;
	
	private String applyUrl;

	public JobResponseDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public JobResponseDto(String title, String company, String location, String applyUrl) {
		super();
		this.title = title;
		this.company = company;
		this.location = location;
		this.applyUrl = applyUrl;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getApplyUrl() {
		return applyUrl;
	}

	public void setApplyUrl(String applyUrl) {
		this.applyUrl = applyUrl;
	}
	
	
	
}
