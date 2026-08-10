package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.CareerReadinessDTO;
import com.careerpath.student.choose.roadmap.dto.GapAnalysisDTO;
import com.careerpath.student.choose.roadmap.service.CareerReadinessService;
import com.careerpath.student.choose.roadmap.service.ResumeGapAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/career-readiness")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CareerReadinessController {

    private final CareerReadinessService careerReadinessService;
    private final ResumeGapAnalysisService gapAnalysisService;

    @GetMapping
    public ResponseEntity<CareerReadinessDTO> getScore(@RequestParam Integer userId) {
        return ResponseEntity.ok(careerReadinessService.getScore(userId));
    }

    @PostMapping("/calculate")
    public ResponseEntity<CareerReadinessDTO> calculateScore(@RequestParam Integer userId) {
        return ResponseEntity.ok(careerReadinessService.calculateScore(userId));
    }

    @GetMapping("/gap-analysis/{trackId}")
    public ResponseEntity<GapAnalysisDTO> getGapAnalysis(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(gapAnalysisService.analyzeGap(userId, trackId));
    }
}
