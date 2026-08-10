package com.careerpath.student.choose.roadmap.controller;

import com.careerpath.student.choose.roadmap.dto.DashboardDTO;
import com.careerpath.student.choose.roadmap.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard(@RequestParam Integer userId) {
        return ResponseEntity.ok(dashboardService.getDashboard(userId));
    }
}
