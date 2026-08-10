package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerReadinessDTO {
    private Double totalScore;
    private Double skillScore;
    private Double projectScore;
    private Double dsaScore;
    private Double resumeScore;
    private Double mockInterviewScore;
    private String readinessLevel;
    private List<String> improvementSuggestions;
    private LocalDateTime calculatedAt;
}
