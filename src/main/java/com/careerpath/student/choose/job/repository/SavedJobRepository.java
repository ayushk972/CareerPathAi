package com.careerpath.student.choose.job.repository;

import com.careerpath.student.choose.job.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    List<SavedJob> findByUserId(Integer userId);
    Optional<SavedJob> findByUserIdAndJobId(Integer userId, Long jobId);
    boolean existsByUserIdAndJobId(Integer userId, Long jobId);
    void deleteByUserIdAndJobId(Integer userId, Long jobId);

    @Modifying
    @Transactional
    @Query("DELETE FROM SavedJob sj WHERE sj.job.id IN :jobIds")
    void deleteByJobIdIn(@Param("jobIds") List<Long> jobIds);

    long countByJobIdIn(List<Long> jobIds);
}
