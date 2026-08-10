package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapTopicDTO {
    private Long id;
    private String topicName;
    private String description;
    private Integer estimatedHours;
    private String difficulty;
    private Integer displayOrder;
    private String status;
    private Boolean assessmentPassed;
    private Integer assessmentScore;
    private List<String> prerequisites;
    private List<LearningResourceDTO> resources;
    
    // Phase 3 Lock/Unlock Logic fields
    private Boolean isLocked;
    private List<String> missingPrerequisites;
}
