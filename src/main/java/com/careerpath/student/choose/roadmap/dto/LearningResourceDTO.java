package com.careerpath.student.choose.roadmap.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningResourceDTO {
    private Long id;
    private String title;
    private String type;
    private String url;
    private String duration;
    private String difficulty;
    private Boolean isFree;
    private String platform;
}
