package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProgressDTO {
    private Long progressId;
    private Integer userId;
    private CareerTrackDTO careerTrack;
    private Double overallProgressPercent;
    private LocalDate startDate;
    private LocalDate estimatedCompletionDate;
    private String status;
    private Integer dailyStudyHours;
    private Long completedTopics;
    private Long totalTopics;
    private List<RoadmapStageDTO> stages;
    private Boolean noRoadmapAvailable;
    private Boolean isEnrolled;
}
