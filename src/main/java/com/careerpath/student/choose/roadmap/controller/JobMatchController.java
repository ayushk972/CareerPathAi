package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.JobMatchDTO;
import com.careerpath.student.choose.roadmap.dto.JobMatchRequest;
import com.careerpath.student.choose.roadmap.service.JobMatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/job-match")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class JobMatchController {

    private final JobMatchService jobMatchService;

    @PostMapping
    public ResponseEntity<JobMatchDTO> matchJob(
            @RequestParam Integer userId,
            @Valid @RequestBody JobMatchRequest request) {
        request.setUserId(userId);
        return ResponseEntity.ok(jobMatchService.matchJob(userId, request));
    }

    @GetMapping("/all")
    public ResponseEntity<List<JobMatchDTO>> matchAllJobs(@RequestParam Integer userId) {
        return ResponseEntity.ok(jobMatchService.matchAllJobs(userId));
    }
}
