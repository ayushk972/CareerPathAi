package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonalizedPlanRequest {

    private String careerGoal;

    @Min(1) @Max(6)
    private Integer yearOfStudy;

    @Min(1) @Max(12)
    @Builder.Default
    private Integer dailyHours = 2;

    @Builder.Default
    private List<String> currentSkills = new ArrayList<>();
}
