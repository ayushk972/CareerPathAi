package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapStageDTO {
    private Long id;
    private String stageName;
    private Integer stageOrder;
    private String description;
    private List<RoadmapTopicDTO> topics;
    private Double progressPercent;
    private Long completedTopics;
    private Long totalTopics;
}
