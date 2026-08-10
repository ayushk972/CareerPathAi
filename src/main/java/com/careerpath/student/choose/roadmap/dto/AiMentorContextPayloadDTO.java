package com.careerpath.student.choose.roadmap.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiMentorContextPayloadDTO {
    private Integer userId;
    private Long careerTrackId;
    private String careerTrackName;
    private String currentStageName;
    private Double overallProgressPercent;
    private String nextLockedTopicName;
    private Double careerReadinessScore;
    private Long completedTopicsCount;
    private Long totalTopicsCount;
}
