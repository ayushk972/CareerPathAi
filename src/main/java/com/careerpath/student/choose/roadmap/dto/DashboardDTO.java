package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    private String currentCareerTrack;
    private Long careerTrackId;
    private Double progressPercent;
    private Long topicsCompleted;
    private Long totalTopics;
    private Long projectsCompleted;
    private Long totalProjects;
    private Double careerReadinessScore;
    private String readinessLevel;
    private Integer dsaEasyCount;
    private Integer dsaMediumCount;
    private Integer dsaHardCount;
    private Integer dsaStreak;
    private Integer dsaTotal;
    private String recommendedNextTopic;
    private List<String> improvementSuggestions;
}

