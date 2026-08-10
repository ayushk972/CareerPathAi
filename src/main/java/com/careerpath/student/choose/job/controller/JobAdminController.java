package com.careerpath.student.choose.job.controller;

import com.careerpath.student.choose.job.service.JobSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/jobs")
@CrossOrigin(origins = "*")
public class JobAdminController {

    @Autowired
    private JobSyncService jobSyncService;

    @PostMapping("/sync")
    public ResponseEntity<Map<String, String>> triggerSync() {
        jobSyncService.performSync();
        return ResponseEntity.ok(Map.of("message", "Job synchronization task has been successfully triggered in the background."));
    }

    @PostMapping("/cleanup")
    public ResponseEntity<Map<String, String>> triggerCleanup() {
        jobSyncService.cleanupExpiredJobs();
        return ResponseEntity.ok(Map.of("message", "Expired job cleanup task executed successfully."));
    }
}
