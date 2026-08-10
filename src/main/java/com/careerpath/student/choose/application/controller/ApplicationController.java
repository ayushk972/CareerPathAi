package com.careerpath.student.choose.application.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpath.student.choose.application.dto.ApplicationDto;
import com.careerpath.student.choose.application.jobRequestDto.ApplyJobRequestDto;
import com.careerpath.student.choose.application.service.ApplicationService;

@RestController
@RequestMapping("/api/jobs")
public class ApplicationController {
	
	@Autowired
	private ApplicationService applicationService;
	
	@PostMapping("/apply")
	public ApplicationDto applyJob(@RequestBody ApplyJobRequestDto request) {
		return applicationService.applyJob(request);
	}
}
