package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatchRequest {

    @NotNull
    private Integer userId;

    @NotNull
    private List<String> jobRequiredSkills;

    private String jobTitle;
    private String companyName;
    private Long jobId;
}
