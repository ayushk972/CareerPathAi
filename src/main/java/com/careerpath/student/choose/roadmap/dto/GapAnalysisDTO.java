package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GapAnalysisDTO {
    private String careerTrack;
    private List<String> requiredSkills;
    private List<String> userSkills;
    private List<String> missingSkills;
    private List<String> missingProjects;
    private List<String> recommendedCertifications;
    private List<String> recommendedTopics;
    private Double gapPercentage;
}
