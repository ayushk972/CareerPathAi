package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollRoadmapRequest {

    @NotNull(message = "Career track ID is required")
    private Long careerTrackId;

    @Min(value = 1, message = "Minimum 1 hour per day")
    @Max(value = 12, message = "Maximum 12 hours per day")
    @Builder.Default
    private Integer dailyStudyHours = 2;

    @Min(value = 1, message = "College year must be between 1 and 4")
    @Max(value = 4, message = "College year must be between 1 and 4")
    private Integer collegeYear;

    @Builder.Default
    private List<String> currentSkills = new ArrayList<>();
}
