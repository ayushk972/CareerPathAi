package com.careerpath.student.choose.job.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO {
    private Long id;
    private String companyName;
    private String role;
    private String location;
    private String description;
    private String salary;
    private String applyLink;
    private String source;
    private String jobType;
    private LocalDateTime createdAt;
    private String requiredSkills;
    private String companyLogo;
    private String experience;
    private boolean isActive;
    private String descriptionClean;
    private String descriptionPreview;
    private String requiredTechnologies;
    private boolean expired;
    
    private String country;
    private String state;
    private String city;
    private String originalLocation;
    private String remoteType;
    private Boolean isIndiaJob;
    private String locationConfidence;
}
