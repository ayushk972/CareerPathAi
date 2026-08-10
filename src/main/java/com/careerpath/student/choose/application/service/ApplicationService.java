package com.careerpath.student.choose.application.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.careerpath.student.choose.application.dto.ApplicationDto;
import com.careerpath.student.choose.application.entity.Application;
import com.careerpath.student.choose.application.jobRequestDto.ApplyJobRequestDto;
import com.careerpath.student.choose.application.repository.ApplicationRepository;

@Service
public class ApplicationService {
	
	@Autowired
	ApplicationRepository applicationRepository;
	
	public ApplicationDto applyJob(ApplyJobRequestDto request) {
		
		if (applicationRepository.findByUserIdAndJobId(request.getUserId(), request.getJobId()).isPresent()) {
			throw new RuntimeException("You have already applied for this job");
			
		}
		
		
		Application application = new Application();
		
		application.setUserId(request.getUserId());
		application.setJobId(request.getJobId());
		application.setStatus("APPLIED");
		application.setAppliedAt(LocalDateTime.now());
		
		
		Application saved = applicationRepository.save(application);
		
		return new ApplicationDto(saved.getId(), saved.getStatus(), "Application submited successfully");
	}
	
	
}
