package com.careerpath.student.choose.job.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.careerpath.student.choose.job.entity.Job;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
	
	List<Job> findByCompanyNameContaining(String companyName);
	
	List<Job> findByRoleContaining(String role);
	
	List<Job> findByLocationContaining(String location);
	
	List<Job> findByRoleContainingAndLocationContaining(String role, String location);
	
	boolean existsByApplyLink(String applyLink);

	Optional<Job> findByExternalJobIdAndSourceApi(String externalJobId, String sourceApi);

	Optional<Job> findByRoleAndCompanyNameAndLocationAndSourceApi(String role, String companyName, String location, String sourceApi);

	List<Job> findByIsActiveTrueAndExpiresAtBefore(LocalDateTime dateTime);

	List<Job> findByIsActiveFalseAndExpiresAtBefore(LocalDateTime dateTime);

	@Modifying
	@Transactional
	@Query("DELETE FROM Job j WHERE j.id IN :jobIds")
	void deleteByIdIn(@Param("jobIds") List<Long> jobIds);
}
