package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerTrackDTO {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private Integer estimatedDurationMonths;
    private String demandLevel;
    private List<RoadmapStageDTO> stages;
    private Long totalTopics;
    private Long totalProjects;
}
