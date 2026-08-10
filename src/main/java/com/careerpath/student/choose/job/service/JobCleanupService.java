package com.careerpath.student.choose.job.service;

import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.job.repository.SavedJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobCleanupService {

    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;

    @Value("${jobs.cleanup.hard-delete-days:7}")
    private int hardDeleteDays;

    /**
     * Scheduled cleanup job executing daily.
     * Default cron: 2 AM daily (0 0 2 * * ?)
     */
    @Scheduled(cron = "${jobs.cleanup.cron:0 0 2 * * ?}")
    @Transactional
    public void performCleanupScheduled() {
        performCleanup();
    }

    /**
     * Core cleanup logic that can be invoked synchronously or via scheduled trigger.
     */
    @Transactional
    public void performCleanup() {
        log.info("Starting expired jobs cleanup task...");
        LocalDateTime now = LocalDateTime.now();

        // 1. Soft Delete: Find active jobs where expiresAt < now and set isActive = false
        List<Job> expiredActiveJobs = jobRepository.findByIsActiveTrueAndExpiresAtBefore(now);
        if (!expiredActiveJobs.isEmpty()) {
            for (Job job : expiredActiveJobs) {
                job.setActive(false);
            }
            jobRepository.saveAll(expiredActiveJobs);
            log.info("Soft-deleted {} expired jobs (marked inactive).", expiredActiveJobs.size());
        } else {
            log.info("No active expired jobs found to soft-delete.");
        }

        // 2. Hard Delete: Find inactive jobs where expiresAt is older than (now - hardDeleteDays)
        LocalDateTime hardDeleteThreshold = now.minusDays(hardDeleteDays);
        List<Job> jobsToHardDelete = jobRepository.findByIsActiveFalseAndExpiresAtBefore(hardDeleteThreshold);
        
        int hardDeletedCount = 0;
        int savedJobsCleanedUp = 0;

        if (!jobsToHardDelete.isEmpty()) {
            List<Long> jobIds = jobsToHardDelete.stream()
                    .map(Job::getId)
                    .collect(Collectors.toList());

            // Count referencing saved jobs before deletion
            savedJobsCleanedUp = (int) savedJobRepository.countByJobIdIn(jobIds);

            // Delete references in saved_jobs first due to foreign key constraints
            savedJobRepository.deleteByJobIdIn(jobIds);
            
            // Hard delete the job entries
            jobRepository.deleteByIdIn(jobIds);
            hardDeletedCount = jobsToHardDelete.size();

            log.info("Hard-deleted {} jobs that were inactive beyond the grace period.", hardDeletedCount);
            log.info("Cleaned up {} bookmarked Saved Job entries.", savedJobsCleanedUp);
        } else {
            log.info("No inactive expired jobs found past the grace period to hard-delete.");
        }

        log.info("Job cleanup task finished. Summary - Soft-deleted: {}, Hard-deleted: {}, Saved Jobs Cleaned: {}",
                expiredActiveJobs.size(), hardDeletedCount, savedJobsCleanedUp);
    }
}
