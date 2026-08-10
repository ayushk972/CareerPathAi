package com.careerpath.student.choose.mentor.dto;

public class MentorRequestDto {

	private String question;
	
	private Long userId;

	public MentorRequestDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public MentorRequestDto(String question, Long userId) {
		super();
		this.question = question;
		this.userId = userId;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	
	
	
	
}
