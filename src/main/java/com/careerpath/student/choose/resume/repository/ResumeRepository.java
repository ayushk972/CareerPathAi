package com.careerpath.student.choose.resume.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpath.student.choose.resume.entity.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
	
	List<Resume> findByUserId(Long userId);
	
	Resume findTopByUserIdOrderByUploadedAtDesc(Long userId);

}
