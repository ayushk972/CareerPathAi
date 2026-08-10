package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRecommendationDTO {
    private String type;
    private String recommendation;
    private String reasoning;
    private String estimatedCompletionDate;
    private List<String> suggestedActions;
}
