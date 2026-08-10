package com.careerpath.student.choose.resume.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.careerpath.student.choose.resume.dto.ResumeResponseDto;
import com.careerpath.student.choose.resume.dto.ResumeUploadRequestDto;
import com.careerpath.student.choose.resume.service.ResumeService;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin(origins = "*")
public class ResumeController {
	
	@Autowired
	private ResumeService resumeService;
	
	
	@PostMapping("/upload")
	public ResumeResponseDto uploadResume(@RequestBody ResumeUploadRequestDto request) {
		return resumeService.uploadResume(request);
	}
	
	
	@GetMapping("/result/{userId}")
	public ResumeResponseDto getResumeResult(@PathVariable Long userId) {
		return resumeService.getResumeResult(userId);
	}
	
	public ResumeResponseDto reAnalyzeResume(@RequestBody  ResumeUploadRequestDto request) {
		return resumeService.uploadResume(request);
	}
}
