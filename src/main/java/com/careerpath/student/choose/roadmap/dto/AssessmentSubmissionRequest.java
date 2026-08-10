package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentSubmissionRequest {
    @NotNull(message = "Topic ID is required")
    private Long topicId;

    // For QUIZ: map of question index to selected answer
    private Map<Integer, String> quizAnswers;

    // For CODING: user output to match against expected output
    private String codingOutput;
}
