package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectUnlockDTO {
    private Long projectId;
    private String title;
    private String description;
    private String difficulty;
    private String githubReference;
    private String expectedDuration;
    private Boolean isUnlocked;
    private List<String> missingRequirements;
    private List<String> completedRequirements;
    private Integer completionPercentage;
    
    // Phase 3 & 6 Lock/Unlock Logic fields
    private Boolean isLocked;
    private List<String> missingPrerequisites;
    private List<String> missingTopics;
}
