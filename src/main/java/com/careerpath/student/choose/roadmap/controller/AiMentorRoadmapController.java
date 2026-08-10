package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.AiRecommendationDTO;
import com.careerpath.student.choose.roadmap.dto.AiMentorContextPayloadDTO;
import com.careerpath.student.choose.roadmap.service.AiMentorRoadmapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai-mentor")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AiMentorRoadmapController {

    private final AiMentorRoadmapService aiMentorRoadmapService;

    @GetMapping("/context")
    public ResponseEntity<AiMentorContextPayloadDTO> getAiMentorContext(
            @RequestParam Integer userId,
            @RequestParam(required = false) Long trackId) {
        return ResponseEntity.ok(aiMentorRoadmapService.getAiMentorContext(userId, trackId));
    }

    @GetMapping("/next-topic")
    public ResponseEntity<AiRecommendationDTO> getNextTopicRecommendation(
            @RequestParam Integer userId) {
        return ResponseEntity.ok(aiMentorRoadmapService.getNextTopicRecommendation(userId));
    }

    @GetMapping("/predict-completion/{trackId}")
    public ResponseEntity<AiRecommendationDTO> predictCompletion(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(aiMentorRoadmapService.predictCompletionDate(userId, trackId));
    }

    @GetMapping("/explain-progress")
    public ResponseEntity<AiRecommendationDTO> explainProgress(
            @RequestParam Integer userId) {
        return ResponseEntity.ok(aiMentorRoadmapService.explainProgress(userId));
    }

    @GetMapping("/project-suggestion")
    public ResponseEntity<AiRecommendationDTO> getProjectSuggestion(
            @RequestParam Integer userId) {
        return ResponseEntity.ok(aiMentorRoadmapService.getProjectSuggestion(userId));
    }
}
