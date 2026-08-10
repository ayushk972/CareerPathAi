package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.AssessmentResponseDTO;
import com.careerpath.student.choose.roadmap.dto.AssessmentSubmissionRequest;
import com.careerpath.student.choose.roadmap.dto.AssessmentSubmissionResponse;
import com.careerpath.student.choose.roadmap.service.AssessmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assessments")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    // Get assessment details by topic ID
    @GetMapping("/topic/{topicId}")
    public ResponseEntity<AssessmentResponseDTO> getAssessmentByTopicId(@PathVariable Long topicId) {
        return ResponseEntity.ok(assessmentService.getAssessmentByTopicId(topicId));
    }

    // Submit assessment answers or output
    @PostMapping("/submit")
    public ResponseEntity<AssessmentSubmissionResponse> submitAssessment(
            @RequestParam Integer userId,
            @Valid @RequestBody AssessmentSubmissionRequest request) {
        return ResponseEntity.ok(assessmentService.submitAssessment(userId, request));
    }
}
