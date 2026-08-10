package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobMatchDTO {
    private String jobTitle;
    private String companyName;
    private Long jobId;
    private Double matchPercentage;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> recommendedTopics;
    private String matchLevel;
}
