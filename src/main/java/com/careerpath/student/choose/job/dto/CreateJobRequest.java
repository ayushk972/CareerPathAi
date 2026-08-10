package com.careerpath.student.choose.job.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job role/title is required")
    private String role;

    @NotBlank(message = "Location is required")
    private String location;

    private String description;

    private String salary;

    @NotBlank(message = "Apply link is required")
    private String applyLink;

    private String source;

    private String jobType;

    private String requiredSkills;
    private String companyLogo;
    private String experience;
}
