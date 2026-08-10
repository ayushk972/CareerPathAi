package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicCompleteRequest {

    @NotNull(message = "Topic ID is required")
    private Long topicId;

    @Min(0) @Max(100)
    private Integer assessmentScore;

    @Builder.Default
    private Boolean skipAssessment = false;
}
