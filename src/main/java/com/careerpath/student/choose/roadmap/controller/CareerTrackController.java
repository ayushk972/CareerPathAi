package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.service.CareerTrackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tracks")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CareerTrackController {

    private final CareerTrackService careerTrackService;

    @GetMapping
    public ResponseEntity<List<CareerTrackDTO>> getAllTracks() {
        return ResponseEntity.ok(careerTrackService.getAllTracks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CareerTrackDTO> getTrackById(@PathVariable Long id) {
        return ResponseEntity.ok(careerTrackService.getTrackById(id));
    }

    @GetMapping("/{id}/progress")
    public ResponseEntity<CareerTrackDTO> getTrackWithProgress(
            @PathVariable Long id,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(careerTrackService.getTrackWithProgress(id, userId));
    }

    @GetMapping("/{id}/topics")
    public ResponseEntity<List<RoadmapTopicDTO>> getTopicsByTrack(
            @PathVariable Long id,
            @RequestParam(required = false) Integer userId) {
        return ResponseEntity.ok(careerTrackService.getTopicsByTrack(id, userId));
    }

    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectUnlockDTO>> getProjectsByTrack(
            @PathVariable Long id,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(careerTrackService.getProjectsByTrack(id, userId));
    }

    @GetMapping("/{id}/resources")
    public ResponseEntity<List<LearningResourceDTO>> getResourcesByTrack(@PathVariable Long id) {
        return ResponseEntity.ok(careerTrackService.getResourcesByTrack(id));
    }
}
