package com.careerpath.student.choose.mentor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpath.student.choose.mentor.entity.MentorHistory;

public interface MentorHistoryRepository extends JpaRepository<MentorHistory, Long> {
	
	List<MentorHistory>findByUserId(Long userId);

	List<MentorHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
	
}
