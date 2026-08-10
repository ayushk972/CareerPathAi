package com.careerpath.student.choose.job.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.careerpath.student.choose.job.entity.WalkInPoster;
import com.careerpath.student.choose.job.repository.WalkInRepository;


@Service
public class WalkInService {

	
	@Autowired
	private WalkInRepository walkinRepository;
	

	public List<WalkInPoster> getAllWalkIns() {
	
	    return walkinRepository.findAll();
	}
	
	
	
	public WalkInPoster getWalkInById(Long id) {
	
	    return walkinRepository.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Walk-In Poster Not Found"));
	}
	
	
	
	
	public WalkInPoster saveWalkIn(
	        WalkInPoster walkInPoster) {
	
	    walkInPoster.setCreatedAt(
	            LocalDateTime.now());
	
	    return walkinRepository.save(
	            walkInPoster);
	}
	
	
	
	
	public WalkInPoster updateWalkIn(
	        Long id,
	        WalkInPoster updatedWalkIn) {
	
	    WalkInPoster existing =
	            getWalkInById(id);
	
	    existing.setCompanyName(
	            updatedWalkIn.getCompanyName());
	
	    existing.setJobRole(
	            updatedWalkIn.getJobRole());
	
	    existing.setLocation(
	            updatedWalkIn.getLocation());
	
	    existing.setWalkInDate(
	            updatedWalkIn.getWalkInDate());
	
	    existing.setPosterUrl(
	            updatedWalkIn.getPosterUrl());
	
	    existing.setApplyLink(
	            updatedWalkIn.getApplyLink());
	
	    existing.setDescription(
	            updatedWalkIn.getDescription());
	
	    return walkinRepository.save(existing);
	}
	
	
	
	public void deleteWalkIn(Long id) {
	
	    walkinRepository.deleteById(id);
	}


}
