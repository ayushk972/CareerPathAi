package com.careerpath.student.choose.job.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.careerpath.student.choose.job.dto.CreateJobRequest;
import com.careerpath.student.choose.job.dto.JobDTO;
import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.service.AdzunaService;
import com.careerpath.student.choose.job.service.JSearchService;
import com.careerpath.student.choose.job.service.JobService;
import com.careerpath.student.choose.job.service.SerpApiService;
import com.careerpath.student.choose.job.service.TheirStackService;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {


    @Autowired
    private JobService jobService;

    @Autowired
    private AdzunaService adzunaService;

    @Autowired
    private JSearchService jSearchService;

    @Autowired
    private SerpApiService serpApiService;

    @Autowired
    private TheirStackService theirStackService;

    @GetMapping
    public ResponseEntity<Page<JobDTO>> getAllJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String experienceRequired,
            @RequestParam(required = false) String technologies,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fetchedAt,desc") String sort) {

        Sort sortOrder = Sort.by(Sort.Direction.DESC, "fetchedAt");
        if (sort != null && !sort.trim().isEmpty()) {
            String[] parts = sort.split(",");
            String field = parts[0].trim();
            Sort.Direction direction = Sort.Direction.DESC;
            if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())) {
                direction = Sort.Direction.ASC;
            }
            sortOrder = Sort.by(direction, field);
        }

        Pageable pageable = PageRequest.of(page, size, sortOrder);

        Page<JobDTO> dtos = jobService.getFilteredJobs(search, location, experienceRequired, technologies, pageable)
                .map(jobService::mapToDTO);

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id) {
        try {
            Job job = jobService.getJobById(id);
            return ResponseEntity.ok(jobService.mapToDTO(job));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/company/{companyName}")
    public ResponseEntity<List<JobDTO>> getJobsByCompany(@PathVariable String companyName) {
        List<JobDTO> dtos = jobService.getJobsByCompany(companyName).stream()
                .map(jobService::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<JobDTO>> getJobsByRole(@PathVariable String role) {
        List<JobDTO> dtos = jobService.getJobByRole(role).stream()
                .map(jobService::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<List<JobDTO>> getJobsByLocation(@PathVariable String location) {
        List<JobDTO> dtos = jobService.findByLocation(location).stream()
                .map(jobService::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search")
    public ResponseEntity<List<JobDTO>> searchJobs(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String remoteType,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) String salaryRange,
            @RequestParam(required = false) String datePosted,
            @RequestParam(required = false) String skills) {
        List<JobDTO> dtos = jobService.filterJobs(role, location, experience, remoteType, 
                company, employmentType, salaryRange, datePosted, skills).stream()
                .map(jobService::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveJob(@RequestBody Map<String, Object> payload) {
        try {
            Integer userId = (Integer) payload.get("userId");
            Number jobIdNum = (Number) payload.get("jobId");
            if (userId == null || jobIdNum == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "userId and jobId are required"));
            }
            jobService.saveJob(userId, jobIdNum.longValue());
            return ResponseEntity.ok(Map.of("message", "Job saved successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/saved")
    public ResponseEntity<?> getSavedJobs(@RequestParam Integer userId) {
        try {
            List<JobDTO> dtos = jobService.getSavedJobs(userId).stream()
                    .map(jobService::mapToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/saved")
    public ResponseEntity<?> deleteSavedJob(
            @RequestParam Integer userId,
            @RequestParam Long jobId) {
        try {
            jobService.deleteSavedJob(userId, jobId);
            return ResponseEntity.ok(Map.of("message", "Job removed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createJob(@Valid @RequestBody CreateJobRequest request) {
        try {
            JobDTO jobDTO = jobService.createJob(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(jobDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/adzuna")
    public String getAdzunaJobs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page) {

        return adzunaService.searchJobs(keyword, page);
    }

    @GetMapping("/jsearch")
    public String getJSearchJobs(
            @RequestParam String query) {

        return jSearchService.searchJobs(query);
    }

    @GetMapping("/serp")
    public String searchFromSerp(
            @RequestParam String keyword) {

        return serpApiService.searchFromSerp(keyword);
    }

    @GetMapping("/theirstack")
    public String getTheirStackJobs(
            @RequestParam String keyword) {

        return theirStackService.searchJobs(keyword);
    }
}


	