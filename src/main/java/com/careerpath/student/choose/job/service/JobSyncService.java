package com.careerpath.student.choose.job.service;

import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class JobSyncService {

    private static final Logger log = LoggerFactory.getLogger(JobSyncService.class);

    @Value("${jobs.retention.days:14}")
    private int retentionDays;

    @Value("${jobs.sync.keywords:Java,Python,React,DevOps}")
    private String keywordsString;

    @Autowired
    private AdzunaService adzunaService;

    @Autowired
    private JSearchService jSearchService;

    @Autowired
    private SerpApiService serpApiService;

    @Autowired
    private TheirStackService theirStackService;

    @Autowired
    private JobService jobService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobExtractionService jobExtractionService;

    @Scheduled(cron = "${jobs.sync.cron:0 0 6,18 * * *}")
    public void scheduledSync() {
        log.info("Scheduled job sync started.");
        performSync();
    }

    @Scheduled(cron = "${jobs.cleanup.cron:0 0 0 * * *}") // daily at midnight
    @Transactional
    public void scheduledCleanup() {
        log.info("Scheduled cleanup of expired jobs started.");
        cleanupExpiredJobs();
    }

    @Async
    @Transactional
    public CompletableFuture<Map<String, Object>> performSync() {
        log.info("Job synchronization task started in background.");
        String[] keywords = keywordsString.split(",");
        
        int totalFetched = 0;
        int totalInserted = 0;
        int totalUpdated = 0;
        int totalSkipped = 0;

        Map<String, Integer> apiCounts = new HashMap<>();
        apiCounts.put("ADZUNA", 0);
        apiCounts.put("JSEARCH", 0);
        apiCounts.put("SERPAPI", 0);
        apiCounts.put("THEIRSTACK", 0);

        for (String keyword : keywords) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) continue;

            log.info("Fetching jobs for keyword: {}", keyword);

            // Fetch from each API
            List<Job> fetchedJobs = new ArrayList<>();

            // 1. Adzuna
            try {
                String raw = adzunaService.searchJobs(keyword, 1);
                List<Job> parsed = jobService.parseAdzunaResponse(raw);
                fetchedJobs.addAll(parsed);
                apiCounts.put("ADZUNA", apiCounts.get("ADZUNA") + parsed.size());
                log.info("Adzuna: fetched {} jobs for keyword: {}", parsed.size(), keyword);
            } catch (Exception e) {
                log.error("Adzuna API sync failed for keyword {}: {}", keyword, e.getMessage());
            }

            // 2. JSearch
            try {
                String raw = jSearchService.searchJobs(keyword);
                List<Job> parsed = jobService.parseJSearchResponse(raw);
                fetchedJobs.addAll(parsed);
                apiCounts.put("JSEARCH", apiCounts.get("JSEARCH") + parsed.size());
                log.info("JSearch: fetched {} jobs for keyword: {}", parsed.size(), keyword);
            } catch (Exception e) {
                log.error("JSearch API sync failed for keyword {}: {}", keyword, e.getMessage());
            }

            // 3. SerpAPI
            try {
                String raw = serpApiService.searchFromSerp(keyword);
                List<Job> parsed = jobService.parseSerpApiResponse(raw);
                fetchedJobs.addAll(parsed);
                apiCounts.put("SERPAPI", apiCounts.get("SERPAPI") + parsed.size());
                log.info("SerpAPI: fetched {} jobs for keyword: {}", parsed.size(), keyword);
            } catch (Exception e) {
                log.error("SerpAPI sync failed for keyword {}: {}", keyword, e.getMessage());
            }

            // 4. TheirStack
            try {
                String raw = theirStackService.searchJobs(keyword);
                List<Job> parsed = jobService.parseTheirStackResponse(raw);
                fetchedJobs.addAll(parsed);
                apiCounts.put("THEIRSTACK", apiCounts.get("THEIRSTACK") + parsed.size());
                log.info("TheirStack: fetched {} jobs for keyword: {}", parsed.size(), keyword);
            } catch (Exception e) {
                log.error("TheirStack API sync failed for keyword {}: {}", keyword, e.getMessage());
            }

            totalFetched += fetchedJobs.size();

            // Process fetched jobs
            for (Job job : fetchedJobs) {
                try {
                    if (!jobService.isValidJob(job)) {
                        totalSkipped++;
                        continue;
                    }

                    Job sanitized = jobService.sanitizeJob(job);
                    Optional<Job> existingOpt = findExistingJob(sanitized);

                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime expiresAt = now.plusDays(retentionDays);

                    if (existingOpt.isPresent()) {
                        Job existing = existingOpt.get();
                        if (detailsChanged(existing, sanitized)) {
                            // Update existing
                            updateJobDetails(existing, sanitized);
                            existing.setFetchedAt(now);
                            existing.setExpiresAt(expiresAt);
                            existing.setActive(true);
                            jobExtractionService.extractAndClean(existing);
                            jobRepository.save(existing);
                            totalUpdated++;
                        } else {
                            // Skipped/Unchanged
                            totalSkipped++;
                        }
                    } else {
                        // Insert new
                        sanitized.setFetchedAt(now);
                        sanitized.setExpiresAt(expiresAt);
                        sanitized.setActive(true);
                        jobExtractionService.extractAndClean(sanitized);
                        jobRepository.save(sanitized);
                        totalInserted++;
                    }
                } catch (Exception e) {
                    log.error("Failed to process job {} from source {}: {}", job.getRole(), job.getSource(), e.getMessage());
                }
            }
        }

        log.info("Job synchronization finished. Total Fetched: {}, Inserted: {}, Updated: {}, Skipped: {}", 
                totalFetched, totalInserted, totalUpdated, totalSkipped);

        Map<String, Object> result = new HashMap<>();
        result.put("status", "SUCCESS");
        result.put("totalFetched", totalFetched);
        result.put("totalInserted", totalInserted);
        result.put("totalUpdated", totalUpdated);
        result.put("totalSkipped", totalSkipped);
        result.put("apiCounts", apiCounts);
        
        return CompletableFuture.completedFuture(result);
    }

    @Transactional
    public void cleanupExpiredJobs() {
        log.info("Starting cleanup of expired jobs...");
        LocalDateTime now = LocalDateTime.now();
        List<Job> expired = jobRepository.findByIsActiveTrueAndExpiresAtBefore(now);
        for (Job job : expired) {
            job.setActive(false);
        }
        if (!expired.isEmpty()) {
            jobRepository.saveAll(expired);
            log.info("Deactivated {} expired jobs.", expired.size());
        } else {
            log.info("No expired jobs to deactivate.");
        }
    }

    private Optional<Job> findExistingJob(Job job) {
        // Primary Check: externalJobId + sourceApi
        if (job.getExternalJobId() != null && !job.getExternalJobId().isEmpty() && job.getSourceApi() != null) {
            Optional<Job> existing = jobRepository.findByExternalJobIdAndSourceApi(job.getExternalJobId(), job.getSourceApi());
            if (existing.isPresent()) {
                return existing;
            }
        }
        // Secondary Check: title (role) + company + location + sourceApi
        return jobRepository.findByRoleAndCompanyNameAndLocationAndSourceApi(
                job.getRole(), job.getCompanyName(), job.getLocation(), job.getSourceApi());
    }

    private boolean detailsChanged(Job existing, Job fetched) {
        return !Objects.equals(existing.getDescription(), fetched.getDescription())
                || !Objects.equals(existing.getSalary(), fetched.getSalary())
                || !Objects.equals(existing.getApplyLink(), fetched.getApplyLink())
                || !Objects.equals(existing.getJobType(), fetched.getJobType())
                || !Objects.equals(existing.getCompanyLogo(), fetched.getCompanyLogo())
                || !Objects.equals(existing.getExperience(), fetched.getExperience());
    }

    private void updateJobDetails(Job target, Job source) {
        target.setDescription(source.getDescription());
        target.setSalary(source.getSalary());
        target.setApplyLink(source.getApplyLink());
        target.setJobType(source.getJobType());
        target.setCompanyLogo(source.getCompanyLogo());
        target.setExperience(source.getExperience());
        target.setRequiredSkills(source.getRequiredSkills());
    }
}
