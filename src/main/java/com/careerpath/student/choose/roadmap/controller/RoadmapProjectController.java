package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.ProjectUnlockDTO;
import com.careerpath.student.choose.roadmap.service.ProjectUnlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RoadmapProjectController {

    private final ProjectUnlockService projectUnlockService;

    // Phase 6 endpoint
    @GetMapping
    public ResponseEntity<List<ProjectUnlockDTO>> getProjects(
            @RequestParam String careerTrack,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(projectUnlockService.getProjectsByTrackNameOrId(userId, careerTrack));
    }

    @GetMapping("/track/{trackId}")
    public ResponseEntity<List<ProjectUnlockDTO>> getProjectsByTrack(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(projectUnlockService.getProjectsForTrack(userId, trackId));
    }

    @GetMapping("/{projectId}/check-unlock")
    public ResponseEntity<ProjectUnlockDTO> checkUnlock(
            @PathVariable Long projectId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(projectUnlockService.checkProjectUnlock(userId, projectId));
    }

    @GetMapping("/track/{trackId}/unlocked")
    public ResponseEntity<List<ProjectUnlockDTO>> getUnlockedProjects(
            @PathVariable Long trackId,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(projectUnlockService.getUnlockedProjects(userId, trackId));
    }
}
