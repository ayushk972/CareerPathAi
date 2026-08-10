package com.careerpath.student.choose.roadmap.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentSubmissionResponse {
    private Boolean passed;
    private Integer score;
    private String message;
    private UserProgressDTO userProgress;
}
