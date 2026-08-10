package com.careerpath.student.choose.roadmap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentPositionDTO {
    private Integer userId;
    private Long careerTrackId;
    private Long stageId;
    private Long topicId;
    private String currentStage;
    private String currentTopic;
}
