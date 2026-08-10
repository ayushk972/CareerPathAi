package com.careerpath.student.choose.roadmap.controller;


import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@RestController
@RequestMapping("/api/roadmap")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RoadmapController {

    private final RoadmapEnrollmentService enrollmentService;
    private final ProgressService progressService;

    @GetMapping("/my-roadmap")
    public ResponseEntity<UserProgressDTO> getMyRoadmap() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(enrollmentService.getMyRoadmap(email));
    }

    // Enroll user in a career track
    @PostMapping("/enroll")
    public ResponseEntity<UserProgressDTO> enrollUser(
            @RequestParam Integer userId,
            @Valid @RequestBody EnrollRoadmapRequest request) {
        return ResponseEntity.ok(enrollmentService.enrollUser(userId, request));
    }

    // Get user's progress on a specific track
    @GetMapping("/progress/{trackId}")
    public ResponseEntity<UserProgressDTO> getUserProgress(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(enrollmentService.getUserRoadmap(userId, trackId));
    }

    // Get all roadmaps for a user
    @GetMapping("/my-roadmaps")
    public ResponseEntity<List<UserProgressDTO>> getAllUserRoadmaps(@RequestParam Integer userId) {
        return ResponseEntity.ok(enrollmentService.getAllUserRoadmaps(userId));
    }

    // Mark topic as complete
    @PostMapping("/topic/complete")
    public ResponseEntity<UserProgressDTO> completeTopic(
            @RequestParam Integer userId,
            @Valid @RequestBody TopicCompleteRequest request) {
        return ResponseEntity.ok(progressService.completeTopic(userId, request));
    }

    // Start topic
    @PostMapping("/topic/start")
    public ResponseEntity<UserProgressDTO> startTopic(
            @RequestParam Integer userId,
            @RequestParam Long topicId) {
        return ResponseEntity.ok(progressService.startTopic(userId, topicId));
    }

    // Get topics with unlock status for a track
    @GetMapping("/topics/{trackId}")
    public ResponseEntity<List<RoadmapTopicDTO>> getUnlockedTopics(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(progressService.getUnlockedTopics(userId, trackId));
    }

    // Get stages with progress
    @GetMapping("/stages/{trackId}")
    public ResponseEntity<List<RoadmapStageDTO>> getAllStagesProgress(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(progressService.getAllStagesProgress(userId, trackId));
    }

    // Get specific stage progress
    @GetMapping("/stage/{stageId}")
    public ResponseEntity<RoadmapStageDTO> getStageProgress(
            @PathVariable Long stageId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(progressService.getStageProgress(userId, stageId));
    }

    // Pause roadmap
    @PutMapping("/pause/{trackId}")
    public ResponseEntity<String> pauseRoadmap(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        enrollmentService.pauseRoadmap(userId, trackId);
        return ResponseEntity.ok("Roadmap paused successfully");
    }

    // Resume roadmap
    @PutMapping("/resume/{trackId}")
    public ResponseEntity<String> resumeRoadmap(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        enrollmentService.resumeRoadmap(userId, trackId);
        return ResponseEntity.ok("Roadmap resumed successfully");
    }

    // Overall progress percentage
    @GetMapping("/overall-progress/{trackId}")
    public ResponseEntity<Double> getOverallProgress(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(progressService.getOverallProgress(userId, trackId));
     }

     @GetMapping("/current-position")
     public ResponseEntity<CurrentPositionDTO> getCurrentPosition(
             @RequestParam Integer userId,
             @RequestParam Long trackId) {
         return ResponseEntity.ok(progressService.getCurrentPosition(userId, trackId));
     }

     @PutMapping("/current-position")
     public ResponseEntity<String> updateCurrentPosition(
             @RequestParam Integer userId,
             @RequestParam Long trackId,
             @RequestParam Long topicId) {
         progressService.updateCurrentPosition(userId, trackId, topicId);
         return ResponseEntity.ok("Current position updated successfully");
     }
 }

        
        
        
        
